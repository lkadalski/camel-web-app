package com;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.yaml.snakeyaml.Yaml;

public class CsvRouteBuilder extends RouteBuilder {

    @SuppressWarnings("unchecked")
    private List<String> loadInputDirs() {
        Yaml yaml = new Yaml();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.yaml")) {
            Map<String, Object> cfg = yaml.load(is);
            return (List<String>) cfg.get("directories");
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load directories", e);
        }
    }

    public void configure() {

        List<String> inputDirs = loadInputDirs();


        for (String dir : inputDirs) {
            from("file:" + dir + "?include=.*\\.csv")
                .routeId("route-csv-"+dir.substring(35))
                .split(body().tokenize("\n")).streaming().filter(body().isNotEqualTo(""))
                .process(this::processLine)
                .to("freemarker:templates/message.ftl")
                .to("seda:queue");
        }
// I would rather use some external queue to decrease responsiblity
        from("seda:queue")
            .routeId("internalQueueRoute")
            .aggregate(constant(true), new GroupedBodyAggregationStrategy())
            .completionTimeout(1000)
            .to("validator:challange/Format.xsd")
            .to("file:src/data?fileName=output.xml");

      
        from("file:src/data?include=.*\\.(xml|json)")
            .routeId("dataRoute")
            .choice()
                .when(header(Exchange.FILE_NAME).endsWith(".xml"))
                    .choice()
                        .when(xpath("/person/city = 'Karlsruhe'"))
                            .log("DE message from XML")
                            .to("file:messages/de")
                        .when(xpath("/person/city = 'London'"))
                            .log("UK message from XML")
                            .transform(constant("foo"))
                            .to("file:messages/uk?fileName=uk.txt&fileExist=Append")
                        .otherwise()
                            .log("Different XML message")
                            .to("file:messages/different")
                    .endChoice()
                .when(header(Exchange.FILE_NAME).endsWith(".json"))
                    .to("direct:jsonRoute")
            .end();

  
        from("direct:jsonRoute")
            .routeId("jsonRoute")
            .unmarshal().json(JsonLibrary.Jackson)
            .filter(jsonpath("$[?(@.city == 'London')]"))
                .log("UK message from JSON")
                .transform(constant("foo"))
                .to("file:messages/uk?fileName=uk.txt&fileExist=Append");

     
        from("timer:restCall?period=5000")
            .routeId("weatherAppRoute")
            .doTry()
                .to("https://dragon.best/api/glax_weather.json?location=&lon=46.9481&lat=7.4474&units=metric&forecast=on")
                .to("file:messages?fileName=response1.json")
            .doCatch(Exception.class)
                .log("ERROR: ${exception.message}")
            .end();

        from("timer:restCall?period=5000")
            .routeId("fakeRestApiRoute")
            .doTry()
              .to("https://fake-rest-api-mobile-apps.vercel.app/api/users/1")
              .to("file:messages?fileName=response2.json")
            .doCatch(Exception.class)
                .log("ERROR: ${exception.message}")
            .end();
    }

    private void processLine(org.apache.camel.Exchange exchange) {
        String line = exchange.getIn().getBody(String.class);
        if (line == null) {
            return;
        }
        // Remove BOM if present
        if (line.startsWith("\uFEFF")) {
            line = line.substring(1);
        }
        line = line.trim();
        if (line.isEmpty()) {
            return;
        }
        log.debug(line);
        String[] parts = line.split("[,;]");
        String code = parts.length > 0 ? parts[0].trim() : "UNKNOWN";
        String itemValue = parts.length > 1 ? parts[1].trim() : "";

        exchange.getIn().setHeader("code", code);
        exchange.getIn().setHeader("itemValue", itemValue);
    }

    public static class GroupedBodyAggregationStrategy implements org.apache.camel.AggregationStrategy {
        @Override
        public org.apache.camel.Exchange aggregate(org.apache.camel.Exchange oldExchange, org.apache.camel.Exchange newExchange) {
            String newBody = newExchange.getIn().getBody(String.class);
            // Extract only the <Item>...</Item> part and trim it
            String item = newBody.replace("<Items>", "").replace("</Items>", "").trim();

            if (oldExchange == null) {
                // First time: start with <Items> and the first item
                newExchange.getIn().setBody("<Items>\n  " + item);
                return newExchange;
            }

            String oldBody = oldExchange.getIn().getBody(String.class);
            // Append a newline, indentation, and the new item
            oldExchange.getIn().setBody(oldBody + "\n  " + item);
            return oldExchange;
        }

        @Override
        public void onCompletion(org.apache.camel.Exchange exchange) {
            if (exchange != null) {
                String body = exchange.getIn().getBody(String.class);
                // Close the <Items> tag
                if (body != null && !body.endsWith("\n</Items>")) {
                    exchange.getIn().setBody(body + "\n</Items>");
                }
            }
        }
    }


}

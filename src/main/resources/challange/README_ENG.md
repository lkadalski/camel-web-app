# README

# Task Description
As part of this application process, you have the opportunity to solve several tasks in the area of Enterprise Application Integration by developing integration interfaces using Apache Camel.

# Technical Requirements
1. Maven (at least Apache Maven 3.8.7) installed  
2. Java (at least openjdk 17.0.9) installed  

## Task 1: Camel Application Setup

1. Navigate to a directory of your choice on your computer.  
2. Generate a new Camel project with Maven. For `groupId`, `artifactId` and `version`, use placeholder values for now:

```bash
mvn archetype:generate -DarchetypeGroupId=org.apache.camel.archetypes -DarchetypeArtifactId=camel-archetype-java -DarchetypeVersion=3.1.0
```

3. Import the created project into your preferred IDE (e.g. IntelliJ IDEA).  
4. Examine the `MyRouteBuilder` class and try to understand how it works.  
5. Start the `MainAp` class and observe the process.  
6. Verify that files have been created in `target/messages`.  

## Task 2: Data Processing and XML Mapping

1. Save the provided test files in a local directory. You can find the data in the directories `SEAIFOO1` to `SEAIFOO3`.  
2. Configure the directory names in a YAML configuration file.  
3. Create a Camel route that reads test files whose file name matches a `.csv` pattern.  
4. Extract the key (which corresponds to the file name) and the associated value from the CSV files.  
5. Use Freemarker to transform the content into an XML structure. The key (`SEAIFOO00x`) should be used as `Code` and the value as `ItemValue` in the XML.  

   **Reference**  
   - https://freemarker.apache.org/index.html  

6. Validate the generated XML against the supplied XSD file `format.xsd`.  
7. Write the validated XML to the `src/data` directory.  

## Task 3: File Processing and Routing

1. Duplicate one of the XML files from `src/data`, name it for example `message3.xml`, and change the names as well as the city to `"Karlsruhe"`.  
2. Familiarize yourself with the documentation of the File component:  
   - https://camel.apache.org/components/latest/file-component.html  
3. Modify the route so  
   4. that XMLs with `city=Karlsruhe` are written to the folder `target/messages/de`,  
   5. that XMLs with `city=London`  
      6. are no longer written to the target with their original content, but instead the constant string `"foo"` is written to the target file, and  
      7. the target file is named `"uk.txt"` instead of using the original file name.  

## Task 4: JSON Processing

1. Duplicate one of the XML files from `src/data`, name it for example `message4.json`, and convert its content to JSON.  
2. Refactor the component so that it works using JSON Path.  

   **References**  
   - https://camel.apache.org/components/4.0.x/languages/jsonpath-language.html  
   - https://camel.apache.org/manual/latest/json.html  
   - https://camel.apache.org/components/3.14.x/dataformats/json-jackson-dataformat.html  

## Task 5: REST API Integration

1. Choose a public API of your choice and perform a REST call against it.  
2. Write the response to a file.  

   - https://camel.apache.org/components/latest/file-component.html  
   - https://camel.apache.org/manual/latest/rest-dsl.html  
   - https://camel.apache.org/components/latest/rest-component.html  

3. Intentionally trigger an error in the selected API, handle it, and write it to the log.
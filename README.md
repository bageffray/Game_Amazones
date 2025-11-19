# Projet de Programmation

Ce dépôt contient trois répertoires importants:

- `<project_name>/`: Code source du projet
- `reports/preliminary`: Code LaTeX du rapport préliminaire.
- `reports/final`: Code LaTeX du rapport final.


## Installation 

Before starting and executing any file or command related to the project you must be located in the /amazons depository 
and you need to run the following command : 
    chmod +x amazons

### Building

Do a clean install of the depedency: 

    mvn clean 


Compile the project: 

    mvn package

The target should be here:

    amazons/target/amazon-1.0.jar
    
And for launching the program you need to call: 

    ./amazons -option argument
## Debuging code 

launch test:

    mvn test

create jacoco report:

    mvn jacoco:report

view jacoco report:

    firefox target/site/jacoco/index.html

Build javadoc:

    mvn javadoc:javadoc
    firefox target/site/apidocs/index.html

Check coding style(google style format):

    mvn checkstyle:check
    firefox target/site/checkstyle.html

Code Checker:

    mvn pmd:check
    firefox target/reports/pmd.html
|
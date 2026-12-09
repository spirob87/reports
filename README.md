# Reporting

This project is licensed under the Apache License, Version 2.0. Copyright 2026 SPYRIDON BILIS. See [LICENSE](LICENSE) for details.


#### Reporting System for OPS Department Users and Report Template Definition

![Architecture for OPS Department users](images/reporting_architecture.png)

#### Reporting System for Users and Report Generation

![User architecture](images/reporting_architecture_user.png)

#### Database Schema

![Database schema with the new tables](images/OPS%20-%20REPORT_DATA_DETAILS.png)

#### Prerequisites

* Docker
* Java 19
* Maven 3.8
    * ###<b>Important: The application does not work correctly when built with Maven from the WSL command line. On Windows, it must be built from Windows Command Prompt. There is no issue on Linux or in Docker.</b>
* apt-get install sshpass

#### Linux cURL: Download and Extract curl

1. Download the [curl 8.3.0 ZIP archive](https://curl.se/download/curl-8.3.0.zip) to your computer.
2. In File Explorer, extract the ZIP archive.
3. In the project folder, create a folder named `curl-linux-x86_64-8.6.0`.
4. Copy the extracted files and folders directly into `<project-folder>\curl-linux-x86_64-8.6.0`. Do not leave them nested inside an additional `curl-8.3.0` folder.

> **Note:** The provided URL is for the curl 8.3.0 source archive. It may not contain a prebuilt Windows `curl.exe`.

#### Windows cURL: Download and Extract curl

1. Download the [curl 8.3.0 ZIP archive](https://curl.se/windows/dl-8.23.0_11/curl-8.23.0_11-win64-mingw.zip) to your computer.
2. In File Explorer, extract the ZIP archive.
3. In the project folder, create a folder named `curl-8.23.0_11-win64-mingw`.
4. Copy the extracted files and folders directly into `<project-folder>\curl-8.23.0_11-win64-mingw`. Do not leave them nested inside an additional `curl-8.3.0` folder.

> **Note:** The provided URL is for the curl 8.3.0 source archive. It may not contain a prebuilt Windows `curl.exe`.


#### SQL Logical Operations Table (OperationType)

| Operator                 | Parameterized example                      | Example with literal SQL values            | JSON value format                                                                                                                            |
|--------------------------|--------------------------------------------|--------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| IN                       | first_name in (:first_name)                | first_name in ('ΣΠΥΡΙΔΩΝ')                 | "value":["ΣΠΥΡΙΔΩΝ"] or "value":[1,2]                                                                                                      |
| NOT_IN                   | first_name not in (:first_name)            | first_name not in ('ΣΠΥΡΙΔΩΝ')             | "value":["ΣΠΥΡΙΔΩΝ"] or "value":[1,2]                                                                                                      |
| BETWEEN                  | first_name between :value1 and :value2     | first_name between :value1 and :value2     | "value":["ΣΠΥΡΙΔΩΝ","ΔΙΟΝΥΣΙΟΣ"] or "value":[1,2]                                                                                          |
| NOT_BETWEEN              | first_name not between :value1 and :value2 | first_name not between :value1 and :value2 | "value":["ΣΠΥΡΙΔΩΝ","ΔΙΟΝΥΣΙΟΣ"] or "value":[1,2]                                                                                          |
| GREATER_THAN             | first_name > :value                        | first_name > :value                        | "value":"ΣΠΥΡΙΔΩΝ" or "value":1                                                                                                            |
| GREATER_THAN_EQUAL       | first_name >= :value                       | first_name >= :value                       | "value":"ΣΠΥΡΙΔΩΝ" or "value":1                                                                                                            |
| LESS_THAN                | first_name < :value                        | first_name < :value                        | "value":"ΣΠΥΡΙΔΩΝ" or "value":1                                                                                                            |
| LESS_THAN_EQUAL          | first_name <= :value                       | first_name <= :value                       | "value":"ΣΠΥΡΙΔΩΝ" or "value":1                                                                                                            |
| NOT_EQUAL                | first_name <> :value                       | first_name <> :value                       | "value":"ΣΠΥΡΙΔΩΝ" or "value":1                                                                                                            |
| EQUAL                    | first_name = :value                        | first_name = :value                        | "value":"ΣΠΥΡΙΔΩΝ" or "value":1                                                                                                            |
| IS                       | first_name is :value                       | first_name is :value                       | Omit this field from the JSON to represent null                                                                                            |
| IS_NOT                   | first_name is not :value                   | first_name is not :value                   | Omit this field from the JSON to represent null                                                                                            |
| LIKE_NO_START_NO_END     | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" remains unchanged in the code. Numeric values remain unchanged as well (for example, "value":1).                       |
| LIKE_ENDS                | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" becomes "value":"%ΣΠΥΡΙΔΩΝ" in the code. Numeric values remain unchanged (for example, "value":1).                     |
| LIKE_STARTS              | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" becomes "value":"ΣΠΥΡΙΔΩΝ%" in the code. Numeric values remain unchanged (for example, "value":1).                     |
| LIKE_STARTS_ENDS         | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" becomes "value":"%ΣΠΥΡΙΔΩΝ%" in the code. Numeric values remain unchanged (for example, "value":1).                   |
| NOT_LIKE_NO_START_NO_END | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" remains unchanged in the code. Numeric values remain unchanged as well (for example, "value":1).                       |
| NOT_LIKE_ENDS            | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" becomes "value":"%ΣΠΥΡΙΔΩΝ" in the code. Numeric values remain unchanged (for example, "value":1).                     |
| NOT_LIKE_STARTS          | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" becomes "value":"ΣΠΥΡΙΔΩΝ%" in the code. Numeric values remain unchanged (for example, "value":1).                     |
| NOT_LIKE_STARTS_ENDS     | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" becomes "value":"%ΣΠΥΡΙΔΩΝ%" in the code. Numeric values remain unchanged (for example, "value":1).                   |


#### Check the Current Database Status Using Liquibase

```bash
mvn liquibase:status -P<environment> -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.path=file:/<project folder(if windows starts with // else starts with /)>/src/main/resources/liquibase-<environment>.properties -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true clean package -X
```

#### Update the Database Using Liquibase

```bash
mvn liquibase:update -D"runtime-user=reporting" -P<environment> -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.path=file:/<project folder(if windows starts with // else starts with /)>/src/main/resources/liquibase-<environment>.properties -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true clean package -X
```

#### Build the Application

1. Open a terminal as a local administrator and navigate to the project folder.

2. In the corresponding application properties file, set `spring.datasource.password` to the DEC-encoded form of the actual database password. Do the same for the username property, `spring.datasource.username`.

3. Set the version in the POM and Docker Compose files where the `REPORTING_VERSION` variable is defined. In the POM, it is configured in the profiles.

4. In the terminal, navigate to the parent directory of the project and run the following command after replacing the values in angle brackets (`<>`) and selecting the appropriate environment.

```bash
./deploy-env.sh \
	-s <password that we agreed to use> \
	-o 1.0-SNAPSHOT \
	-v 1.0-SNAPSHOT \
	-m /mnt/c/opt/apache-maven-3.8.8 \
	-p /mnt/c/opt/REPORTING/reporting \
	-e dev \
	-j /mnt/c/opt/jdk-19.0.2_linux-x64_bin.tar/jdk-19.0.2_linux-x64_bin/jdk-19.0.2
```

Example Windows path: `file:\\\C:\opt\REPORTING\reporting2\src\main\resources\application-dev.properties`

Example Unix path: `/tmp/reporting2/src/main/resources/application-dev.properties`

`<Environment>` can be one of the following: `dev`, `prod`, `testd`, `test`, or `dmatst`.

The corresponding command for `dmatst` is:

```bash
./deploy-env.sh \
	-s <password that we agreed to use> \
	-o 1.0-SNAPSHOT \
	-v 1.0-SNAPSHOT \
	-m /mnt/c/opt/apache-maven-3.8.8 \
	-p /mnt/c/opt/REPORTING/reporting \
	-e dmatst \
	-j /mnt/c/opt/jdk-19.0.2_linux-x64_bin.tar/jdk-19.0.2_linux-x64_bin/jdk-19.0.2
```

#### Encrypt a Password Using Jasypt
```cmd
mvn jasypt:encrypt-value -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.value=<password we need to encrypt> -X
```

#### Decrypt Passwords Using Jasypt
```cmd
mvn jasypt:decrypt-value -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.value=<password we encrypted previously in the aformentioned command>
```

#### Encrypt a Password in application-<environment>.properties Using Jasypt
```cmd
mvn jasypt:encrypt -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.path="file:\<project folder(if windows starts with // else starts with /)>\src\main\resources\application-<environment>.properties" -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true -P<environment> clean install package -X
```

#### Run the Application
From the `target` directory, run the following command:
```cmd
java.exe -Djasypt.encryptor.password=<password that we have commonly aggreed> -XX:TieredStopAtLevel=1 -noverify -Dspring.profiles.active=<environment> -Dspring.output.ansi.enabled=always -Dcom.sun.management.jmxremote -Dspring.jmx.enabled=true -Dspring.liveBeansView.mbeanDomain -Dspring.application.admin.enabled=true -Dfile.encoding=UTF-8 -classpath "C:\opt\REPORTING\reporting2\target\classes;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.0.0\spring-boot-starter-web-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter\3.0.0\spring-boot-starter-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot\3.0.0\spring-boot-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.0.0\spring-boot-autoconfigure-3.0.0.jar;C:\Users\sbilis\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar;C:\Users\sbilis\.m2\repository\org\yaml\snakeyaml\1.33\snakeyaml-1.33.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.0.0\spring-boot-starter-json-3.0.0.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.14.1\jackson-databind-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.14.1\jackson-annotations-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.14.1\jackson-core-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.14.1\jackson-datatype-jdk8-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.14.1\jackson-datatype-jsr310-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.14.1\jackson-module-parameter-names-2.14.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.0.0\spring-boot-starter-tomcat-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.1\tomcat-embed-core-10.1.1.jar;C:\Users\sbilis\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.1\tomcat-embed-websocket-10.1.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-web\6.0.2\spring-web-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-webmvc\6.0.2\spring-webmvc-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-aop\6.0.2\spring-aop-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-expression\6.0.2\spring-expression-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-context-support\6.0.2\spring-context-support-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-beans\6.0.2\spring-beans-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-context\6.0.2\spring-context-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-core\6.0.2\spring-core-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-jcl\6.0.2\spring-jcl-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.0.0\spring-boot-starter-validation-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.1\tomcat-embed-el-10.1.1.jar;C:\Users\sbilis\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.0.Final\hibernate-validator-8.0.0.Final.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\classmate\1.5.1\classmate-1.5.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.0.0\spring-boot-starter-logging-3.0.0.jar;C:\Users\sbilis\.m2\repository\ch\qos\logback\logback-classic\1.4.5\logback-classic-1.4.5.jar;C:\Users\sbilis\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.19.0\log4j-to-slf4j-2.19.0.jar;C:\Users\sbilis\.m2\repository\org\apache\logging\log4j\log4j-api\2.19.0\log4j-api-2.19.0.jar;C:\Users\sbilis\.m2\repository\org\slf4j\jul-to-slf4j\2.0.4\jul-to-slf4j-2.0.4.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-actuator\3.0.0\spring-boot-starter-actuator-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-actuator-autoconfigure\3.0.0\spring-boot-actuator-autoconfigure-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-actuator\3.0.0\spring-boot-actuator-3.0.0.jar;C:\Users\sbilis\.m2\repository\io\micrometer\micrometer-observation\1.10.2\micrometer-observation-1.10.2.jar;C:\Users\sbilis\.m2\repository\io\micrometer\micrometer-commons\1.10.2\micrometer-commons-1.10.2.jar;C:\Users\sbilis\.m2\repository\io\micrometer\micrometer-core\1.10.2\micrometer-core-1.10.2.jar;C:\Users\sbilis\.m2\repository\org\hdrhistogram\HdrHistogram\2.1.12\HdrHistogram-2.1.12.jar;C:\Users\sbilis\.m2\repository\org\latencyutils\LatencyUtils\2.0.3\LatencyUtils-2.0.3.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.0.0\spring-boot-starter-data-jpa-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-aop\3.0.0\spring-boot-starter-aop-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\aspectj\aspectjweaver\1.9.9.1\aspectjweaver-1.9.9.1.jar;C:\Users\sbilis\.m2\repository\org\hibernate\orm\hibernate-core\6.1.5.Final\hibernate-core-6.1.5.Final.jar;C:\Users\sbilis\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\sbilis\.m2\repository\org\hibernate\common\hibernate-commons-annotations\6.0.2.Final\hibernate-commons-annotations-6.0.2.Final.jar;C:\Users\sbilis\.m2\repository\org\jboss\jandex\2.4.2.Final\jandex-2.4.2.Final.jar;C:\Users\sbilis\.m2\repository\net\bytebuddy\byte-buddy\1.12.19\byte-buddy-1.12.19.jar;C:\Users\sbilis\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.0\jakarta.inject-api-2.0.0.jar;C:\Users\sbilis\.m2\repository\org\antlr\antlr4-runtime\4.10.1\antlr4-runtime-4.10.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\data\spring-data-jpa\3.0.0\spring-data-jpa-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\data\spring-data-commons\3.0.0\spring-data-commons-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-orm\6.0.2\spring-orm-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-tx\6.0.2\spring-tx-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-aspects\6.0.2\spring-aspects-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.0.0\spring-boot-starter-jdbc-3.0.0.jar;C:\Users\sbilis\.m2\repository\com\zaxxer\HikariCP\5.0.1\HikariCP-5.0.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-jdbc\6.0.2\spring-jdbc-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\hibernate\orm\hibernate-jpamodelgen\6.2.5.Final\hibernate-jpamodelgen-6.2.5.Final.jar;C:\Users\sbilis\.m2\repository\org\jboss\logging\jboss-logging\3.5.0.Final\jboss-logging-3.5.0.Final.jar;C:\Users\sbilis\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.0\jakarta.xml.bind-api-4.0.0.jar;C:\Users\sbilis\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.0\jakarta.activation-api-2.1.0.jar;C:\Users\sbilis\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.1\jaxb-runtime-4.0.1.jar;C:\Users\sbilis\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.1\jaxb-core-4.0.1.jar;C:\Users\sbilis\.m2\repository\org\eclipse\angus\angus-activation\1.0.0\angus-activation-1.0.0.jar;C:\Users\sbilis\.m2\repository\org\glassfish\jaxb\txw2\4.0.1\txw2-4.0.1.jar;C:\Users\sbilis\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.1\istack-commons-runtime-4.1.1.jar;C:\Users\sbilis\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar;C:\Users\sbilis\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar;C:\Users\sbilis\.m2\repository\org\projectlombok\lombok\1.18.30\lombok-1.18.30.jar;C:\Users\sbilis\.m2\repository\net\bull\javamelody\javamelody-spring-boot-starter\1.91.0\javamelody-spring-boot-starter-1.91.0.jar;C:\Users\sbilis\.m2\repository\net\bull\javamelody\javamelody-core\1.91.0\javamelody-core-1.91.0.jar;C:\Users\sbilis\.m2\repository\org\jrobin\jrobin\1.5.9\jrobin-1.5.9.jar;C:\Users\sbilis\.m2\repository\org\mapstruct\mapstruct\1.5.3.Final\mapstruct-1.5.3.Final.jar;C:\Users\sbilis\.m2\repository\com\oracle\database\jdbc\ojdbc11\21.9.0.0\ojdbc11-21.9.0.0.jar;C:\Users\sbilis\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar;C:\Users\sbilis\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-compress\1.25.0\commons-compress-1.25.0.jar;C:\Users\sbilis\.m2\repository\org\apache\poi\poi\4.1.2\poi-4.1.2.jar;C:\Users\sbilis\.m2\repository\commons-codec\commons-codec\1.15\commons-codec-1.15.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-collections4\4.4\commons-collections4-4.4.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-math3\3.6.1\commons-math3-3.6.1.jar;C:\Users\sbilis\.m2\repository\com\zaxxer\SparseBitSet\1.2\SparseBitSet-1.2.jar;C:\Users\sbilis\.m2\repository\org\apache\poi\poi-ooxml-schemas\4.1.2\poi-ooxml-schemas-4.1.2.jar;C:\Users\sbilis\.m2\repository\org\apache\poi\poi-ooxml\4.1.2\poi-ooxml-4.1.2.jar;C:\Users\sbilis\.m2\repository\com\github\virtuald\curvesapi\1.06\curvesapi-1.06.jar;C:\Users\sbilis\.m2\repository\org\jxls\jxls-poi\2.12.0\jxls-poi-2.12.0.jar;C:\Users\sbilis\.m2\repository\org\slf4j\slf4j-api\2.0.4\slf4j-api-2.0.4.jar;C:\Users\sbilis\.m2\repository\org\slf4j\jcl-over-slf4j\2.0.4\jcl-over-slf4j-2.0.4.jar;C:\Users\sbilis\.m2\repository\org\jxls\jxls\2.12.0\jxls-2.12.0.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-jexl3\3.2\commons-jexl3-3.2.jar;C:\Users\sbilis\.m2\repository\commons-beanutils\commons-beanutils\1.9.4\commons-beanutils-1.9.4.jar;C:\Users\sbilis\.m2\repository\commons-collections\commons-collections\3.2.2\commons-collections-3.2.2.jar;C:\Users\sbilis\.m2\repository\ch\qos\logback\logback-core\1.4.5\logback-core-1.4.5.jar;C:\Users\sbilis\.m2\repository\org\apache\xmlbeans\xmlbeans\3.1.0\xmlbeans-3.1.0.jar;C:\Users\sbilis\.m2\repository\com\itextpdf\itextpdf\5.5.13.3\itextpdf-5.5.13.3.jar;C:\Users\sbilis\.m2\repository\org\dhatim\fastexcel\0.12.3\fastexcel-0.12.3.jar;C:\Users\sbilis\.m2\repository\com\github\rzymek\opczip\1.0.2\opczip-1.0.2.jar;C:\Users\sbilis\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.0.3\springdoc-openapi-starter-webmvc-ui-2.0.3.jar;C:\Users\sbilis\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.0.3\springdoc-openapi-starter-webmvc-api-2.0.3.jar;C:\Users\sbilis\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.0.3\springdoc-openapi-starter-common-2.0.3.jar;C:\Users\sbilis\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.8\swagger-core-jakarta-2.2.8.jar;C:\Users\sbilis\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.8\swagger-annotations-jakarta-2.2.8.jar;C:\Users\sbilis\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.8\swagger-models-jakarta-2.2.8.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.14.1\jackson-dataformat-yaml-2.14.1.jar;C:\Users\sbilis\.m2\repository\org\webjars\swagger-ui\4.17.1\swagger-ui-4.17.1.jar;C:\Users\sbilis\.m2\repository\org\webjars\webjars-locator-core\0.52\webjars-locator-core-0.52.jar;C:\Users\sbilis\.m2\repository\io\github\classgraph\classgraph\4.8.149\classgraph-4.8.149.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-lang3\3.12.0\commons-lang3-3.12.0.jar;C:\Users\sbilis\.m2\repository\com\github\ulisesbocchio\jasypt-spring-boot-starter\3.0.4\jasypt-spring-boot-starter-3.0.4.jar;C:\Users\sbilis\.m2\repository\com\github\ulisesbocchio\jasypt-spring-boot\3.0.4\jasypt-spring-boot-3.0.4.jar;C:\Users\sbilis\.m2\repository\org\jasypt\jasypt\1.9.3\jasypt-1.9.3.jar" gr.reporting.aosd.reporting.Application
```

Set the `jasypt.encryptor.password` parameter to the password used to decrypt the application's configuration.

#### Run/Debug Configuration

![Run/debug configuration](images/run_debug_configuration.png)

### Deploy the Application to the Appropriate Environment
From the project directory, run the following commands:

```cmd
mvn docker:build -P<environment> -Djasypt.encryptor.password=<password that we have commonly aggreed> -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true
export SERVER_PORT = <server port dependent on profile>
export SERVER_DEBUG_PORT = <server debug port dependent on profile>
export SECRET_KEY = <password that we have commonly aggreed>
docker compose up -d
```

### Examples

#### 1. Example: Defining a Report Template as an OPS Department User

Open [Create a Report Type in Swagger](http://192.168.101.201:8083/swagger-ui/index.html#/reportTypeController/createReportType).

The JSON request body is:

```json

```

This report has two parameters: `<table name 1>` and `<table name 2>`.
`<table name 1>` is associated with the query:
```sql

```
`<table name 2>` is associated with the query:
```sql

```
The additional difference is that `<table name 1>` has an optional `last_name` parameter. You can use it as an additional filter or omit it.

After selecting Execute, the response should have an HTTP `200 OK` status. The corresponding `curl` command is:
```CURL

```

#### 2. Example: Generating a Report as a User

Open [Generate a Report in Swagger](http://192.168.101.201:8083/swagger-ui/index.html#/reportGeneratorController/downloadDocReport).

The JSON request body is:

```json

```

This JSON contains the input data required to generate the report.


#### 3. Example: Generating a Simple Report

a. Create a report definition:
```json

```


b. Generate the simple report defined above:

```json
{
  "canWriteReport": false,
  "fontSize": 10.0,
  "rotate": true,
  "paperSheetType": "A4",
  "reportExtension": "PDF",
  "dbInput": {
    "dbNamedParameterValues": [
      {
        "namedParameter": "first_name",
        "value": ["ΣΠΥΡΙΔΩΝ"]
      }
    ]
  }
}
``` 

Where:

i. `rotate`: Specifies whether the PDF should use landscape (horizontal) or portrait (vertical) orientation.

ii. `fontSize`: Specifies the font size.

iii. `paperSheetType`: Specifies the page size. Supported values are A1, A2, A3, and A4.

iv. `reportExtension`: Specifies whether the report should be generated as an Excel file or a PDF.

v. `canWriteReport`: Specifies whether to save the report to ownCloud.

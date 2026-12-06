# Reporting


#### Λειτουργικότητα συστήματος Αναφορών για χρήστη Τμήματος ΟΠΣ και Ορισμό Προτύπου Αναφοράς

![Αρχιτεκτονική χρήστη Τμήματος ΟΠΣ](images/reporting_architecture.png)

#### Λειτουργικότητα συστήματος Αναφορών για χρήστη και παραγωγή Αναφοράς

![Αρχιτεκτονική χρήστη](images/reporting_architecture_user.png)

#### Σχήμα της βάσης δεδομένων

![Σχήμα της βάσης δεδομένων με τους νέους πίνακες](images/OPS%20-%20REPORT_DATA_DETAILS.png)

#### Προαπαιτούμενα

* Docker
* Java 19
* maven 3.8
    * ###<b> Σημαντική Παρατήρηση: Η εφαρμογή όταν χτίζεται με maven και από WSL command line δε λειτουργεί σωστά. Στα windows συγκεκριμένα πρέπει να χτίζεται από Windows cmd. Στα Linux και στο Docker δεν υπάρχει θέμα.</b>
* apt-get install sshpass

#### Πίνακας Λογικών Πράξεων SQL (OperationType)

| Λογικός Τελεστής         | Παράδειγμα με παραμέτρους                  | Παράδειγμα με πραγματικά δεδομένα σε SQL   | Μορφή εισόδου σαν value στο field του Json                                                                                                  |
|--------------------------|--------------------------------------------|--------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| IN                       | first_name in (:first_name)                | first_name in ('ΣΠΥΡΙΔΩΝ')                 | "value":["ΣΠΥΡΙΔΩΝ"] ή "value":[1,2]                                                                                                        |
| NOT_IN                   | first_name not in (:first_name)            | first_name not in ('ΣΠΥΡΙΔΩΝ')             | "value":["ΣΠΥΡΙΔΩΝ"] ή "value":[1,2]                                                                                                        |
| BETWEEN                  | first_name between :value1 and :value2     | first_name between :value1 and :value2     | "value":["ΣΠΥΡΙΔΩΝ","ΔΙΟΝΥΣΙΟΣ"] ή "value":[1,2]                                                                                            |
| NOT_BETWEEN              | first_name not between :value1 and :value2 | first_name not between :value1 and :value2 | "value":["ΣΠΥΡΙΔΩΝ","ΔΙΟΝΥΣΙΟΣ"] ή "value":[1,2]                                                                                            |
| GREATER_THAN             | first_name > :value                        | first_name > :value                        | "value":"ΣΠΥΡΙΔΩΝ" ή "value":1                                                                                                              |
| GREATER_THAN_EQUAL       | first_name >= :value                       | first_name >= :value                       | "value":"ΣΠΥΡΙΔΩΝ" ή "value":1                                                                                                              |
| LESS_THAN                | first_name < :value                        | first_name < :value                        | "value":"ΣΠΥΡΙΔΩΝ" ή "value":1                                                                                                              |
| LESS_THAN_EQUAL          | first_name <= :value                       | first_name <= :value                       | "value":"ΣΠΥΡΙΔΩΝ" ή "value":1                                                                                                              |
| NOT_EQUAL                | first_name <> :value                       | first_name <> :value                       | "value":"ΣΠΥΡΙΔΩΝ" ή "value":1                                                                                                              |
| EQUAL                    | first_name = :value                        | first_name = :value                        | "value":"ΣΠΥΡΙΔΩΝ" ή "value":1                                                                                                              |
| IS                       | first_name is :value                       | first_name is :value                       | δε δηλώνω καθόλου στο json το πεδίο που σημαίνει null                                                                                       |
| IS_NOT                   | first_name is not :value                   | first_name is not :value                   | δε δηλώνω καθόλου στο json το πεδίο που σημαίνει null                                                                                       |
| LIKE_NO_START_NO_END     | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα παραμένει "value":"ΣΠΥΡΙΔΩΝ". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1 |
| LIKE_ENDS                | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα γίνεται "value":"%ΣΠΥΡΙΔΩΝ". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1  |
| LIKE_STARTS              | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα γίνεται "value":"ΣΠΥΡΙΔΩΝ%". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1  |
| LIKE_STARTS_ENDS         | first_name like :value                     | first_name like :value                     | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα γίνεται "value":"%ΣΠΥΡΙΔΩΝ%". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1 |
| NOT_LIKE_NO_START_NO_END | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα παραμένει "value":"ΣΠΥΡΙΔΩΝ". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1 |
| NOT_LIKE_ENDS            | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα γίνεται "value":"%ΣΠΥΡΙΔΩΝ". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1  |
| NOT_LIKE_STARTS          | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα γίνεται "value":"ΣΠΥΡΙΔΩΝ%". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1  |
| NOT_LIKE_STARTS_ENDS     | first_name not like :value                 | first_name not like :value                 | "value":"ΣΠΥΡΙΔΩΝ" και μέσα στον κώδικα γίνεται "value":"%ΣΠΥΡΙΔΩΝ%". Για αριθμούς πάντα και μέσα στον κώδικα και κατά την είσοδο "value":1 |


#### Έλεγχος της τωρινής κατάστασης της βάσης δεδομένων με χρήση της βιβλιοθήκης liquibase

```bash
mvn liquibase:status -P<environment> -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.path=file:/<project folder(if windows starts with // else starts with /)>/src/main/resources/liquibase-<environment>.properties -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true clean package -X
```

#### Ενημέρωση της βάσης δεδομένων με χρήση της βιβλιοθήκης liquibase

```bash
mvn liquibase:update -D"runtime-user=reporting" -P<environment> -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.path=file:/<project folder(if windows starts with // else starts with /)>/src/main/resources/liquibase-<environment>.properties -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true clean package -X
```

#### Build Application

1. Ανοίγω ένα τερματικό ως τοπικός διαχειριστής πηγαίνω στο φάκελο του project.

2. Αλλάζω το αντίστοιχο αρχείο με ιδιότητες του προγράμματος(properties file) `spring.datasource.password` στην παρακάτω μορφοποίηση DEC(το αληθηνό password στη βάση δεδομένων).
Tο ίδιο κάνω και για το όνομα χρήστη `spring.datasource.username`

3. Προσαρμόζω το version σε POM και docker compose εσωτερικά στα αντίστοιχα αρχεία, όπου δηλώνεται η μεταβλητή REPORTING_VERSION.
Στο POM ορίζεται εκεί που ορίζω τα profiles.

4. Πηγαίνω ένα φάκελο πάνω στο τερματικό (εννοώντας το φάκελο του project) and τρέχω την ακόλουθη εντολή αφού αντικαταστήσω τις τιμές που βρίσκονται μέσα σε μονά εισαγωγικά (`<>`) και αφού καθορίσω το αντίστοιχο περιβάλλον.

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

Παράδειγμα path για windows: `file:\\\C:\opt\REPORTING\reporting2\src\main\resources\application-dev.properties`

Παράδειγμα path για Unix: `/tmp/reporting2/src/main/resources/application-dev.properties`

Όπου `<Περιβάλλον>` μπορεί να είναι ένα από τα παρακάτω `dev` or `prod` or `testd` or `test` or `dmatst`

Αντίστοιχο παράδειγμα για dmatst είναι παρακάτω:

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

#### Παραγωγή password με χρήση jasypt
```cmd
mvn jasypt:encrypt-value -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.value=<password we need to encrypt> -X
```

#### Αποκρυπτογράφηση passwords με χρήση jasypt
```cmd
mvn jasypt:decrypt-value -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.value=<password we encrypted previously in the aformentioned command>
```

#### Χτίσιμο password με χρήση jasypt εντός του application-<environment>.properties
```cmd
mvn jasypt:encrypt -Djasypt.encryptor.password=<password that we have commonly aggreed> -Djasypt.plugin.path="file:\<project folder(if windows starts with // else starts with /)>\src\main\resources\application-<environment>.properties" -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true -P<environment> clean install package -X
```

#### Run Application
Μέσα από τον φακελο `target` τρέχω την παρακάτω εντολή
```cmd
java.exe -Djasypt.encryptor.password=<password that we have commonly aggreed> -XX:TieredStopAtLevel=1 -noverify -Dspring.profiles.active=<environment> -Dspring.output.ansi.enabled=always -Dcom.sun.management.jmxremote -Dspring.jmx.enabled=true -Dspring.liveBeansView.mbeanDomain -Dspring.application.admin.enabled=true -Dfile.encoding=UTF-8 -classpath "C:\opt\REPORTING\reporting2\target\classes;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.0.0\spring-boot-starter-web-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter\3.0.0\spring-boot-starter-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot\3.0.0\spring-boot-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.0.0\spring-boot-autoconfigure-3.0.0.jar;C:\Users\sbilis\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar;C:\Users\sbilis\.m2\repository\org\yaml\snakeyaml\1.33\snakeyaml-1.33.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.0.0\spring-boot-starter-json-3.0.0.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.14.1\jackson-databind-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.14.1\jackson-annotations-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.14.1\jackson-core-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.14.1\jackson-datatype-jdk8-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.14.1\jackson-datatype-jsr310-2.14.1.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.14.1\jackson-module-parameter-names-2.14.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.0.0\spring-boot-starter-tomcat-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.1\tomcat-embed-core-10.1.1.jar;C:\Users\sbilis\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.1\tomcat-embed-websocket-10.1.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-web\6.0.2\spring-web-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-webmvc\6.0.2\spring-webmvc-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-aop\6.0.2\spring-aop-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-expression\6.0.2\spring-expression-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-context-support\6.0.2\spring-context-support-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-beans\6.0.2\spring-beans-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-context\6.0.2\spring-context-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-core\6.0.2\spring-core-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-jcl\6.0.2\spring-jcl-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.0.0\spring-boot-starter-validation-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.1\tomcat-embed-el-10.1.1.jar;C:\Users\sbilis\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.0.Final\hibernate-validator-8.0.0.Final.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\classmate\1.5.1\classmate-1.5.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.0.0\spring-boot-starter-logging-3.0.0.jar;C:\Users\sbilis\.m2\repository\ch\qos\logback\logback-classic\1.4.5\logback-classic-1.4.5.jar;C:\Users\sbilis\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.19.0\log4j-to-slf4j-2.19.0.jar;C:\Users\sbilis\.m2\repository\org\apache\logging\log4j\log4j-api\2.19.0\log4j-api-2.19.0.jar;C:\Users\sbilis\.m2\repository\org\slf4j\jul-to-slf4j\2.0.4\jul-to-slf4j-2.0.4.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-actuator\3.0.0\spring-boot-starter-actuator-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-actuator-autoconfigure\3.0.0\spring-boot-actuator-autoconfigure-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-actuator\3.0.0\spring-boot-actuator-3.0.0.jar;C:\Users\sbilis\.m2\repository\io\micrometer\micrometer-observation\1.10.2\micrometer-observation-1.10.2.jar;C:\Users\sbilis\.m2\repository\io\micrometer\micrometer-commons\1.10.2\micrometer-commons-1.10.2.jar;C:\Users\sbilis\.m2\repository\io\micrometer\micrometer-core\1.10.2\micrometer-core-1.10.2.jar;C:\Users\sbilis\.m2\repository\org\hdrhistogram\HdrHistogram\2.1.12\HdrHistogram-2.1.12.jar;C:\Users\sbilis\.m2\repository\org\latencyutils\LatencyUtils\2.0.3\LatencyUtils-2.0.3.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.0.0\spring-boot-starter-data-jpa-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-aop\3.0.0\spring-boot-starter-aop-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\aspectj\aspectjweaver\1.9.9.1\aspectjweaver-1.9.9.1.jar;C:\Users\sbilis\.m2\repository\org\hibernate\orm\hibernate-core\6.1.5.Final\hibernate-core-6.1.5.Final.jar;C:\Users\sbilis\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\sbilis\.m2\repository\org\hibernate\common\hibernate-commons-annotations\6.0.2.Final\hibernate-commons-annotations-6.0.2.Final.jar;C:\Users\sbilis\.m2\repository\org\jboss\jandex\2.4.2.Final\jandex-2.4.2.Final.jar;C:\Users\sbilis\.m2\repository\net\bytebuddy\byte-buddy\1.12.19\byte-buddy-1.12.19.jar;C:\Users\sbilis\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.0\jakarta.inject-api-2.0.0.jar;C:\Users\sbilis\.m2\repository\org\antlr\antlr4-runtime\4.10.1\antlr4-runtime-4.10.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\data\spring-data-jpa\3.0.0\spring-data-jpa-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\data\spring-data-commons\3.0.0\spring-data-commons-3.0.0.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-orm\6.0.2\spring-orm-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-tx\6.0.2\spring-tx-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-aspects\6.0.2\spring-aspects-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.0.0\spring-boot-starter-jdbc-3.0.0.jar;C:\Users\sbilis\.m2\repository\com\zaxxer\HikariCP\5.0.1\HikariCP-5.0.1.jar;C:\Users\sbilis\.m2\repository\org\springframework\spring-jdbc\6.0.2\spring-jdbc-6.0.2.jar;C:\Users\sbilis\.m2\repository\org\hibernate\orm\hibernate-jpamodelgen\6.2.5.Final\hibernate-jpamodelgen-6.2.5.Final.jar;C:\Users\sbilis\.m2\repository\org\jboss\logging\jboss-logging\3.5.0.Final\jboss-logging-3.5.0.Final.jar;C:\Users\sbilis\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.0\jakarta.xml.bind-api-4.0.0.jar;C:\Users\sbilis\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.0\jakarta.activation-api-2.1.0.jar;C:\Users\sbilis\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.1\jaxb-runtime-4.0.1.jar;C:\Users\sbilis\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.1\jaxb-core-4.0.1.jar;C:\Users\sbilis\.m2\repository\org\eclipse\angus\angus-activation\1.0.0\angus-activation-1.0.0.jar;C:\Users\sbilis\.m2\repository\org\glassfish\jaxb\txw2\4.0.1\txw2-4.0.1.jar;C:\Users\sbilis\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.1\istack-commons-runtime-4.1.1.jar;C:\Users\sbilis\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar;C:\Users\sbilis\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar;C:\Users\sbilis\.m2\repository\org\projectlombok\lombok\1.18.30\lombok-1.18.30.jar;C:\Users\sbilis\.m2\repository\net\bull\javamelody\javamelody-spring-boot-starter\1.91.0\javamelody-spring-boot-starter-1.91.0.jar;C:\Users\sbilis\.m2\repository\net\bull\javamelody\javamelody-core\1.91.0\javamelody-core-1.91.0.jar;C:\Users\sbilis\.m2\repository\org\jrobin\jrobin\1.5.9\jrobin-1.5.9.jar;C:\Users\sbilis\.m2\repository\org\mapstruct\mapstruct\1.5.3.Final\mapstruct-1.5.3.Final.jar;C:\Users\sbilis\.m2\repository\com\oracle\database\jdbc\ojdbc11\21.9.0.0\ojdbc11-21.9.0.0.jar;C:\Users\sbilis\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar;C:\Users\sbilis\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-compress\1.25.0\commons-compress-1.25.0.jar;C:\Users\sbilis\.m2\repository\org\apache\poi\poi\4.1.2\poi-4.1.2.jar;C:\Users\sbilis\.m2\repository\commons-codec\commons-codec\1.15\commons-codec-1.15.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-collections4\4.4\commons-collections4-4.4.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-math3\3.6.1\commons-math3-3.6.1.jar;C:\Users\sbilis\.m2\repository\com\zaxxer\SparseBitSet\1.2\SparseBitSet-1.2.jar;C:\Users\sbilis\.m2\repository\org\apache\poi\poi-ooxml-schemas\4.1.2\poi-ooxml-schemas-4.1.2.jar;C:\Users\sbilis\.m2\repository\org\apache\poi\poi-ooxml\4.1.2\poi-ooxml-4.1.2.jar;C:\Users\sbilis\.m2\repository\com\github\virtuald\curvesapi\1.06\curvesapi-1.06.jar;C:\Users\sbilis\.m2\repository\org\jxls\jxls-poi\2.12.0\jxls-poi-2.12.0.jar;C:\Users\sbilis\.m2\repository\org\slf4j\slf4j-api\2.0.4\slf4j-api-2.0.4.jar;C:\Users\sbilis\.m2\repository\org\slf4j\jcl-over-slf4j\2.0.4\jcl-over-slf4j-2.0.4.jar;C:\Users\sbilis\.m2\repository\org\jxls\jxls\2.12.0\jxls-2.12.0.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-jexl3\3.2\commons-jexl3-3.2.jar;C:\Users\sbilis\.m2\repository\commons-beanutils\commons-beanutils\1.9.4\commons-beanutils-1.9.4.jar;C:\Users\sbilis\.m2\repository\commons-collections\commons-collections\3.2.2\commons-collections-3.2.2.jar;C:\Users\sbilis\.m2\repository\ch\qos\logback\logback-core\1.4.5\logback-core-1.4.5.jar;C:\Users\sbilis\.m2\repository\org\apache\xmlbeans\xmlbeans\3.1.0\xmlbeans-3.1.0.jar;C:\Users\sbilis\.m2\repository\com\itextpdf\itextpdf\5.5.13.3\itextpdf-5.5.13.3.jar;C:\Users\sbilis\.m2\repository\org\dhatim\fastexcel\0.12.3\fastexcel-0.12.3.jar;C:\Users\sbilis\.m2\repository\com\github\rzymek\opczip\1.0.2\opczip-1.0.2.jar;C:\Users\sbilis\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.0.3\springdoc-openapi-starter-webmvc-ui-2.0.3.jar;C:\Users\sbilis\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.0.3\springdoc-openapi-starter-webmvc-api-2.0.3.jar;C:\Users\sbilis\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.0.3\springdoc-openapi-starter-common-2.0.3.jar;C:\Users\sbilis\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.8\swagger-core-jakarta-2.2.8.jar;C:\Users\sbilis\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.8\swagger-annotations-jakarta-2.2.8.jar;C:\Users\sbilis\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.8\swagger-models-jakarta-2.2.8.jar;C:\Users\sbilis\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.14.1\jackson-dataformat-yaml-2.14.1.jar;C:\Users\sbilis\.m2\repository\org\webjars\swagger-ui\4.17.1\swagger-ui-4.17.1.jar;C:\Users\sbilis\.m2\repository\org\webjars\webjars-locator-core\0.52\webjars-locator-core-0.52.jar;C:\Users\sbilis\.m2\repository\io\github\classgraph\classgraph\4.8.149\classgraph-4.8.149.jar;C:\Users\sbilis\.m2\repository\org\apache\commons\commons-lang3\3.12.0\commons-lang3-3.12.0.jar;C:\Users\sbilis\.m2\repository\com\github\ulisesbocchio\jasypt-spring-boot-starter\3.0.4\jasypt-spring-boot-starter-3.0.4.jar;C:\Users\sbilis\.m2\repository\com\github\ulisesbocchio\jasypt-spring-boot\3.0.4\jasypt-spring-boot-3.0.4.jar;C:\Users\sbilis\.m2\repository\org\jasypt\jasypt\1.9.3\jasypt-1.9.3.jar" gr.reporting.aosd.reporting.Application
```

Στην παράμετρο  ```jasypt.encryptor.password``` θέτουμε τον κωδικό να αποκρυπτογραφήσει την εφαρμογή

#### Run/Debug Configuration

![Run/Debug Configuration](images/run_debug_configuration.png)

### Deploy Application στο αντίστοιχο περιβάλλον
Μέσα στον φάκελο του project τρέχω τις παρακάτω εντολές:

```cmd
mvn docker:build -P<environment> -Djasypt.encryptor.password=<password that we have commonly aggreed> -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true
export SERVER_PORT = <server port dependent on profile>
export SERVER_DEBUG_PORT = <server debug port dependent on profile>
export SECRET_KEY = <password that we have commonly aggreed>
docker compose up -d
```

### Παραδείγματα

#### 1. Παράδειγμα Εφαρμογής από την πλευρα του χρήστη Τμήματος ΟΠΣ για ορισμό προτύπου αναφοράς

Από το url [Δημιουργία Report Type από το Swagger](http://192.168.101.201:8083/swagger-ui/index.html#/reportTypeController/createReportType)

Παρακάτω είναι το json body:

```json

```

Υπάρχουν 2 παράμετροι σε αυτό το report το ένα είναι το `<table name 1>` και το άλλο είναι το `<table name 2>`.
Tο `<table name 1>` συνδέεται με το query
```sql

```
ενώ το `<table name 2>` συνδέεται με το query
```sql

```
Η επιπλέον διαφορά με το <table name 1> είναι ότι έχει μια επιπλέον παράμετρο ως `last_name` το οποίο είναι και προαιρέτικο.
Αν θέλουμε το βάζουμε ως επιπλέον φίλτρο ή όχι.

Πατώντας execute θα πρέπει να δούμε το αποτέλεσμα με 200 ΟΚ HTTP status code
μαζί με το curl του
```CURL

```

#### 2. Παράδειγμα Εφαρμογής από την πλευρα του χρήστη για Παραγωγή Αναφοράς 

Από το url [Παραγωγή Report από το Swagger](http://192.168.101.201:8083/swagger-ui/index.html#/reportGeneratorController/downloadDocReport)

Παρακάτω είναι το json body:

```json

```

Σε αυτό το json δίνουμε τα δεδομένα εισόδου για την παραγωγή της Αναφοράς μας


#### 3. Παράδειγμα απλής παραγωγής αναφοράς

α. Δημιουργία Ορισμού αναφοράς:
```json

```


β. Παραγωγή της πιο άνω απλής Αναφοράς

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

Όπου:

i. rotate: Δηλώνει αν θέλουμε να τυπώσουμε το pdf σε μορφή οριζόντιων σελίδων (portrait) ή κάθετα οριζόμενων σελίδων.

ii. fontSize: Δηλώνει το μέγεθος της γραμματοσειράς.

iii. paperSheetType: Δηλώνει τον τύπο της σελίδας που τυπώνουμε. Ανήκει στο παρακάτω σύνολο: Α1, Α2, Α3, Α4.

iv. reportExtension: Δηλώνει αν θέλουμε να τυπώσουμε το report σε μορφή excel ή μορφή pdf.

v. canWriteReport: Δηλώνει αν θέλουμε να σώσουμε την Αναφορά στο OwnCloud ή όχι

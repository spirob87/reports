#!/bin/bash

while getopts "s:o:v:m:p:e:j:c:d:w:" opt
do
   case "$opt" in
      s ) SECRET_KEY="$OPTARG" ;;
      o ) REPORTING_VERSION_OLD="$OPTARG" ;;
      v ) REPORTING_VERSION="$OPTARG" ;;
      m ) M2_HOME="$OPTARG" ;;
	    p ) PROJECT_DIR="$OPTARG" ;;
	    e ) ENVIRONMENT="$OPTARG" ;;
	    j ) JAVA_HOME="$OPTARG" ;;
	    c ) OWNCLOUD_CLEAR="$OPTARG" ;;
	    d ) DEPLOY_TO_SERVER_USERNAME="$OPTARG" ;;
	    w ) DEPLOY_TO_SERVER_PASSWORD="$OPTARG" ;;
   esac
done

# 1.0-SNAPSHOT
# Print helpFunction in case parameters are empty
if [ -z "$SECRET_KEY" ] || [ -z "$REPORTING_VERSION" ] || [ -z "$REPORTING_VERSION_OLD" ] || [ -z "$M2_HOME" ] || [ -z "$PROJECT_DIR" ] || [ -z "$ENVIRONMENT" ] || [ -z "$JAVA_HOME" ]
then
   echo "Μερικές ή όλες οι παράμετροι είναι άδειες";
   exit 1;
fi

if [ -z "$DEPLOY_TO_SERVER_USERNAME" ] && [ ! -z "$DEPLOY_TO_SERVER_PASSWORD" ]
then
   echo "Αν δηλώσετε το username για να γίνει deploy στον εξυπηρετητή, πρέπει υποχρεωτικά να δηλώσετε και τον κωδικό";
   exit 1;
fi

set -x

echo $SECRET_KEY
echo $REPORTING_VERSION
echo $REPORTING_VERSION_OLD
echo $M2_HOME
echo $PROJECT_DIR
echo $ENVIRONMENT
echo $JAVA_HOME
echo $DEPLOY_TO_SERVER_USERNAME

export PATH=$PATH:$JAVA_HOME/bin:$M2_HOME/bin

echo $PATH

if [ -z "$DEPLOY_TO_SERVER_USERNAME" ] && [ -z "$DEPLOY_TO_SERVER_PASSWORD" ]
then
  docker container stop reporting-reporting-1 && docker container rm reporting-reporting-1
  docker container stop reporting_reporting_1 && docker container rm reporting_reporting_1
  docker image rm reporting:$REPORTING_VERSION_OLD
  if [ ! -z "$OWNCLOUD_CLEAR" ]
  then
    docker container stop reporting-owncloud-1
    docker container rm reporting-owncloud-1
    docker container stop reporting_owncloud_1
    docker container rm reporting_owncloud_1
    docker image rm owncloud/server:10.0
  fi
  docker network rm spirob87-reporting-net
  echo 'deploy to local'
else
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container stop reporting-reporting-1
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container rm reporting-reporting-1
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container stop reporting_reporting_1
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container rm reporting_reporting_1
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker image rm reporting:$REPORTING_VERSION_OLD
  if [ ! -z "$OWNCLOUD_CLEAR" ]
  then
    sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container stop reporting-owncloud-1
    sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container rm reporting-owncloud-1
    sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container stop reporting_owncloud_1
    sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker container rm reporting_owncloud_1
    sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker image rm owncloud/server:10.0
  fi
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 docker network rm spirob87-reporting-net
  echo 'deploy to server'
fi

# /data/reporting

mvn jasypt:encrypt -Djasypt.encryptor.password=$SECRET_KEY -Djasypt.plugin.path=file:/$PROJECT_DIR/src/main/resources/application-$ENVIRONMENT.properties -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true -P$ENVIRONMENT clean install package -X
# /home/sbilis/apache-maven-3.8.8/bin
mvn docker:build -Djasypt.encryptor.password=$SECRET_KEY -P$ENVIRONMENT -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true

if [ -z "$DEPLOY_TO_SERVER_USERNAME" ] && [ -z "$DEPLOY_TO_SERVER_PASSWORD" ]
then
  export SECRET_KEY=$SECRET_KEY
  docker compose up reporting -d
else
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 mkdir -p /data/reporting/target/docker/reporting/$REPORTING_VERSION/build
  rsync -avz -e 'ssh -q' target/docker/reporting/$REPORTING_VERSION/build $DEPLOY_TO_SERVER_USERNAME@192.168.101.201:/data/reporting/target/docker/reporting/$REPORTING_VERSION/
  rsync -avz -e 'ssh -q' docker-compose.yml $DEPLOY_TO_SERVER_USERNAME@192.168.101.201:/data/reporting/
  rsync -avz -e 'ssh -q' deploy-docker.sh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201:/data/reporting/
  sshpass -p $DEPLOY_TO_SERVER_PASSWORD ssh $DEPLOY_TO_SERVER_USERNAME@192.168.101.201 /data/reporting/deploy-docker.sh -t $SECRET_KEY
fi


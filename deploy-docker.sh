#!/bin/bash

while getopts "t:" opt
do
   case "$opt" in
      t ) SECRET_KEY="$OPTARG" ;;
   esac
done

if [ -z "$SECRET_KEY" ]
then
   echo "Μερικές ή όλες οι παράμετροι είναι άδειες";
   exit 1;
fi

export SECRET_KEY=$SECRET_KEY && cd /data/reporting && docker-compose up -d reporting
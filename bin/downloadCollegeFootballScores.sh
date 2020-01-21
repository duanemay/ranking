#!/bin/bash
basedir="$(dirname "$0")"

JAR_FILE=target/ranking-all-1.0-SNAPSHOT.jar

if [ ! -f $JAR_FILE ];
then
   echo "Building $JAR_FILE..."
   $basedir/buildAll.sh
fi

java -cp $JAR_FILE com.mayhoo.data.DownloadCollegeFootballScores

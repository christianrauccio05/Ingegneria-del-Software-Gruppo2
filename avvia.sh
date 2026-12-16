#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

./mvnw test
./mvnw exec:java -Dexec.mainClass="it.unisa.diem.ingsoft.progettogruppo2.unibook.UniBookApp" -Dexec.cleanupDaemonThreads=false
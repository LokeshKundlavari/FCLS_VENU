cd C:\Vas\New folder\Code\FCLS\FCLS-USC
cd C:
mvn -X build-helper:parse-version versions:set -DnewVersion=${parsedVersion.majorVersion}.${parsedVersion.minorVersion}.${parsedVersion.nextIncrementalVersion}
cd C:\Vas\New folder\Code\FCLS\msgmgr\FCLS-msgmgr
cd C:
mvn -X build-helper:parse-version versions:set -DnewVersion=${parsedVersion.majorVersion}.${parsedVersion.minorVersion}.${parsedVersion.nextIncrementalVersion}

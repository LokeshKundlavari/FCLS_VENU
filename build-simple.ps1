# Simple Maven Build Wrapper for FCLS
# Downloads Maven 3.9.9 directly and builds the project

$MAVEN_URL = "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
$MAVEN_HOME = "C:\maven-3.9.9"
$MVN_ZIP = "C:\maven-3.9.9-bin.zip"

# Try to get Maven from local cached location first
if (Test-Path "$MAVEN_HOME\bin\mvn.cmd") {
    Write-Output "Maven found at $MAVEN_HOME"
} else {
    Write-Output "Downloading Maven 3.9.9..."
    try {
        $ProgressPreference = 'SilentlyContinue'
        Invoke-WebRequest -Uri $MAVEN_URL -OutFile $MVN_ZIP -UseBasicParsing
        Write-Output "Extracting Maven..."
        Expand-Archive -Path $MVN_ZIP -DestinationPath "C:\" -Force
        Write-Output "Maven installed at $MAVEN_HOME"
    } catch {
        Write-Error "Failed to download Maven: $_"
        exit 1
    }
}

# Add Maven to PATH
$env:PATH = "$MAVEN_HOME\bin;" + $env:PATH

# Change to FCLS-Base and build
cd C:\code\FCLS-Base
Write-Output "Building FCLS-Base..."
& "$MAVEN_HOME\bin\mvn.cmd" clean install -DskipTests

exit $LASTEXITCODE

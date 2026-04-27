# Super POM POC

In Maven, a Super POM is the default parent POM (Project Object Model) that all Maven projects implicitly inherit from. It provides a basic structure and configuration, such as default settings, build configurations, and behavior that apply to all Maven projects unless explicitly overridden in your project's pom.xml.

Creating a custom Super POM in Maven offers several benefits, especially in large projects or organizations where consistency, maintainability, and standardization are critical. A custom Super POM extends the default behavior of Maven's built-in Super POM, providing centralized control over configurations, dependencies, and build settings for all projects that inherit from it. 
It simplifies dependency management, reduces duplication of configuration, and makes maintenance easier by centralizing control in one POM file

## Key Benefits of a Custom Super POM:

### 1. Centralized Configuration:

- You can define project-wide settings (such as repository URLs, build plugins, reporting, etc.) in one place, avoiding redundancy across multiple pom.xml files in different modules or projects.
- Any change in configuration can be made once in the custom Super POM and propagated automatically to all inheriting projects, ensuring consistency.

```xml
# Example

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.8.1</version>
            <configuration>
                <source>11</source>
                <target>11</target>
            </configuration>
        </plugin>
    </plugins>
</build>

```
By setting the Java compiler version in the custom Super POM, all child projects will automatically use the specified version.


### 2. Version Control and Dependency Management:
- You can centralize and control the versions of libraries and plugins across projects, ensuring all projects use the same, approved versions of dependencies.
- Helps in avoiding version conflicts and "dependency hell" when working with multiple modules or libraries.

```xml
# Example
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-core</artifactId>
            <version>5.3.9</version>
        </dependency>
    </dependencies>
</dependencyManagement>

```
This ensures that all child projects use the specified version of spring-core.

### 3. Standardization:
- A custom Super POM allows organizations to standardize their build process, enforcing best practices such as code formatting rules, security policies, or the use of specific plugins.
- This reduces the risk of discrepancies between project builds and ensures that all projects follow organizational guidelines.

```xml
# Example
<reporting>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-checkstyle-plugin</artifactId>
            <version>3.1.1</version>
        </plugin>
    </plugins>
</reporting>

```

### 4. Ease of Maintenance:
- With a custom Super POM, common configurations are maintained centrally. If a dependency version, plugin version, or build configuration needs updating, you can update it in one place, and the changes will propagate to all projects that inherit from the Super POM.
- This simplifies maintenance and reduces the likelihood of human error from manually updating configurations across multiple projects.

### 5. Environment-Specific Profiles:
You can define profiles within the custom Super POM to handle environment-specific configurations such as different build settings, dependencies, or properties for production, staging, or development environments. This allows you to customize behavior for different use cases while keeping the same base configuration.

```xml
#Example

<profiles>
    <profile>
        <id>production</id>
        <properties>
            <env>prod</env>
        </properties>
    </profile>
    <profile>
        <id>development</id>
        <properties>
            <env>dev</env>
        </properties>
    </profile>
</profiles>

```

## FCLS Super POM
![fcls super pom structure](images/super-pom.drawio.png "title") 

Using Maven's POM inheritance model, the FCLS Super POM serves as the parent POM for all modules in FCLS. These modules can be separate spring boot applications, or just libraries which are common to other modules.
Version, dependency management, and build configurations can now be managed in FCLS super POM.
FCLS super POM also extends/depends on spring boot parent. This makes available spring and spring boot libraries to all its child modules.

Below is an example:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	
	<groupId>com.finexcore</groupId>
	<artifactId>superpom-poc</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<packaging>pom</packaging>

	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>3.3.4</version>
		<relativePath /> <!-- lookup parent from repository -->
	</parent>

	<!-- FCLS wide properties defined here -->
	<properties>
		<java.version>17</java.version>
		<fcls.core.version>1.0.1</fcls.core.version>
	</properties>

	<modules>
		<module>gateway</module>
		<module>past-due</module>
		<module>fcls-core</module>
	</modules>

	<dependencyManagement>
		<dependencies>
			<dependency>
				<groupId>com.finexcore</groupId>
				<artifactId>fcls-core</artifactId>
				<version>${fcls.core.version}</version>
			</dependency>
		</dependencies>
	</dependencyManagement>

</project>
```

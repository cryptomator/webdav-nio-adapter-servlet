[![Build Status](https://github.com/cryptomator/webdav-nio-adapter-servlet/workflows/Build/badge.svg)](https://github.com/cryptomator/webdav-nio-adapter-servlet/actions?query=workflow%3ABuild+branch%3Adevelop)
[![Maven Central](https://img.shields.io/maven-central/v/org.cryptomator/webdav-nio-adapter-servlet.svg?maxAge=86400)](https://repo1.maven.org/maven2/org/cryptomator/webdav-nio-adapter-servlet/)
[![Javadocs](http://www.javadoc.io/badge/org.cryptomator/webdav-nio-adapter-servlet.svg)](http://www.javadoc.io/doc/org.cryptomator/webdav-nio-adapter-servlet)

# webdav-nio-adapter-servlet
Serves directory contents specified by a `java.nio.file.Path` via a WebDAV servlet. Based on Apache Jackrabbit.

## Maven integration

```xml
<dependencies>
  <dependency>
    <groupId>org.cryptomator</groupId>
    <artifactId>webdav-nio-adapter-servlet</artifactId>
    <version>2.0.0</version>
  </dependency>
  <!-- not pulled in transitively (provided scope): supply the Servlet 6.0 API yourself, unless your servlet container (e.g. Jetty 12 ee10) already does -->
  <dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
    <version>6.0.0</version>
  </dependency>
</dependencies>
```

## Java Platform Module System

The jar is a named module:

```java
requires org.cryptomator.frontend.webdav.servlet;
```

It requires `jakarta.servlet` and `org.apache.jackrabbit.webdav` transitively, because their types appear in its API.

## License

This project is dual-licensed under the AGPLv3 for FOSS projects as well as a commercial license for independent software vendors and resellers. If you want to use this library in applications, that are *not* licensed under the AGPL, feel free to contact our [support team](https://cryptomator.org/help/).

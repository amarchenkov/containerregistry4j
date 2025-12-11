# ContainerRegistry4j
It is a Java library that allows you to programmatically interact with Docker and OCI container registries (like Docker Hub, Artifactory, GHCR, etc.) to pull and push container images—all without needing a local Docker daemon installed or running.

---
1) Implement pusher - algo to push image to a remote repository

## Quick start

### Install
1) Maven
    ```xml
    <dependency>
        <groupId>io.github.amarchenkov</groupId>
        <artefactId>containerregistry4j</artefactId>
        <version>0.0.1</version>
    </dependency>

2) Gradle
   ```groovy
    dependencies {
        implementation 'io.github.amarchenkov:containerregistry4j:0.1.1'
    } 
   
---
### Remote images

1) Pull image

   ```java
   import com.fasterxml.jackson.databind.ObjectMapper;
   import io.github.amarchenkov.containerregistry.auth.AuthInfo;
   import io.github.amarchenkov.containerregistry.core.Image;
   import io.github.amarchenkov.containerregistry.name.Reference;
   import io.github.amarchenkov.containerregistry.spec.remote.ImagePuller;
   import org.apache.hc.client5.http.classic.HttpClient;
   import org.apache.hc.client5.http.impl.classic.HttpClients;
   
   ObjectMapper mapper = new ObjectMapper();
   HttpClient client = HttpClients.createDefault();
   ImagePuller puller = new ImagePuller(client, mapper);
   
   Image image = puller.pull(Reference.parse("nginx:latest"), AuthInfo.anonymouse());
   ```
2) Push image

---
### TAR archive images

Read image from `.tar` archive

```java
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.amarchenkov.containerregistry.core.Image;
import io.github.amarchenkov.containerregistry.name.Tag;
import io.github.amarchenkov.containerregistry.spec.tarball.DockerImageReader;

ObjectMapper mapper = new ObjectMapper();
DockerImageReader reader = new DockerImageReader(mapper);
Image image = reader.readImageFromPath(Path.of("path/to/image.tar"), Tag.of("image_name:latest"));

System.out.println(image.getImageId());
```

---
### OCI images
TDB
---
### Docker Daemon images
TBD
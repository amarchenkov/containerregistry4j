# ContainerRegistry4j
Library for working with container registries 

## Links

- https://central.sonatype.org/publish/publish-portal-maven/
- https://medium.com/@hydrurdgn/a-step-by-step-guide-to-publishing-your-maven-project-to-maven-central-repository-7a8928b5e5f5
- https://habr.com/ru/articles/830630/
- http://central.sonatype.com/account
- https://www.douglashellinger.com/explainer/container-oci-registry/pull-a-public-container-image/
- https://tech.michaelaltfield.net/2024/09/03/container-download-curl-wget/
- https://blog.knoldus.com/docker-manifest-a-peek-into-images-manifest-json-files/
- https://stackoverflow.com/questions/36339514/how-docker-calculates-the-hash-of-each-layer-is-it-deterministic
- https://gist.github.com/aaronlehmann/b42a2eaf633fc949f93b#id-definitions-and-calculations

---

## Roadmap

1) Implement puller - pull remote container images to local machine
2) Read tarball archives of saved container images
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

---
### Docker Daemon images

Read image from Docker Daemon
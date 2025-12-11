# Process of pulling image

1) Obtain token
   1) Request realm and service - use repository scope
   2) Make request to obtained realm - use **service** as query param (**account** in case of Basic auth) and credential data
2) Get image Digest
3) Request image manifest
   1) If IndexManifest received - find required platform manifest hash and repeat step 3
4) Obtain image config file by manifest data
5) Obtain layers archives by manifest data
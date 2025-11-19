# Process of pulling image

1) Obtain token
   1) Request realm and service - use repository scope
   2) Make request to obtained realm - use **service** as query param (**account** in case of Basic auth) and credential data
2) Get image Digest
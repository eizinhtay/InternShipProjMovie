# InternShipProjMovie

The home screen loads popular movies, genres, search results, and poster images from
The Movie Database (TMDB) API. Retrofit handles the movie data requests and Gson
maps responses into DTOs. Add your TMDB v3 API key to the untracked
`local.properties` file before building:

```properties
apiKey=YOUR_TMDB_V3_API_KEY
```

The app requests the first page of popular or search results. Category chips filter
the currently displayed results. The key is embedded in the Android app at build
time, so `local.properties` keeps it out of Git but does not keep it secret from
someone who has the APK.

Posters load from TMDB's image host. If that host cannot be reached, the app retries
through the public [wsrv.nl](https://wsrv.nl/) image cache. This sends the public
TMDB poster URL to that service.

## Authentication

The app includes register and login screens and saves the returned access token in
Preferences DataStore. A saved token restores the session on launch; Log out removes
it. Configure your authentication API in the untracked `local.properties` file:

```properties
authBaseUrl=https://your-auth-service.example/api/
```

The current API adapter expects `POST register` with `name`, `email`, and `password`,
and `POST login` with `email` and `password`. A successful response must include
`accessToken` or `access_token`. Registration may return no token; the app then logs
in with the same credentials. Change `AuthApi` and the auth DTOs if your service uses
different paths or fields. Until `authBaseUrl` is configured, tapping **Log in**
opens the movie home screen as a temporary guest session without saving a token.
Registration still requires the authentication API.

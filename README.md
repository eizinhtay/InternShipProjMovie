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

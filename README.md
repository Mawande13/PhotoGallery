# PhotoGallery

An Android photo gallery app built for **CSIQ 6823: Advanced Mobile Development**. It follows the patterns of **Chapter 20 (Making Network Requests)** and **Chapter 21 (SearchView and DataStore)** of *Android Programming: The Big Nerd Ranch Guide* (5th edition), using the free [Lorem Picsum](https://picsum.photos) API instead of Flickr, so no API key is needed.

**Author:** `<Your Name>` · **Student number:** `<Your Student Number>`

---

## Features

**Chapter 20: Networking**
- Downloads a list of photos from the internet with **Retrofit**.
- Parses the JSON response into Kotlin objects with **Moshi**.
- Shows the photos in a 3-column grid (**RecyclerView** + `GridLayoutManager`).
- Loads, caches and fades in images with **Coil**.
- All network work runs in **coroutines**, so the UI never freezes.

**Chapter 21: Search and persistence**
- A **SearchView** in the app bar filters the photos by author name.
- The search text is saved with **Jetpack DataStore**, so the filter is still active after you close and reopen the app.
- A **Clear Search** option in the overflow menu (⋮) removes the filter.

**Extras**
- Loading spinner while photos download.
- Clear error message with a **Retry** button when there is no internet.
- "No photos found" message when a search has no matches.
- Fast thumbnails (300×300) instead of full-size originals.

---

## Screenshots

> Add your screenshots to a `screenshots/` folder in the project root and keep these links, or delete this section.

| Photo grid | Search results | Filter kept after restart |
|---|---|---|
| ![Grid](screenshots/grid.png) | ![Search](screenshots/search.png) | ![Persisted](screenshots/persisted.png) |

---

## How it works

```
 Lorem Picsum API
 GET /v2/list?page=1&limit=100
        │  JSON
        ▼
 PicsumApi (Retrofit)  ──►  PhotoRepository (+ Moshi)
                                   │
                                   ▼
 PreferencesRepository ──►  PhotoGalleryViewModel  ──►  PhotoGalleryFragment ──► PhotoAdapter (Coil)
   (DataStore: saved query)   combines photos + query      draws grid, spinner,       shows each photo
                              + loading + error into       messages and SearchView
                              one UI state (StateFlow)
```

1. `PhotoGalleryViewModel` downloads the photo list **once** through `PhotoRepository`.
2. It combines the photos, the saved search text from DataStore, and the loading and error flags into one `PhotoGalleryUiState`.
3. `PhotoGalleryFragment` observes that state (only while the screen is visible) and redraws the grid.
4. When the student submits a search, the query is saved to DataStore. The flow emits the new value, so the list is **re-filtered instantly with no new network call**.

Picsum has no search endpoint, so searching is a case-insensitive "contains" match on the **author name**, applied locally to the downloaded list.

---

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/csiq6823/photogallery/
│   ├── MainActivity.kt                 Hosts the toolbar and the fragment
│   ├── PhotoGalleryApplication.kt      Creates the preferences singleton at app start
│   ├── PhotoGalleryFragment.kt         Grid, status messages, SearchView menu
│   ├── PhotoGalleryViewModel.kt        UI state (photos + query + loading + error)
│   ├── PhotoAdapter.kt                 ListAdapter + DiffUtil + Coil image loading
│   ├── PhotoRepository.kt              Retrofit + Moshi setup, fetches photos
│   ├── PreferencesRepository.kt        Jetpack DataStore (saved search text)
│   ├── GalleryItem.kt                  Data class for one photo (Moshi model)
│   └── api/
│       └── PicsumApi.kt                Retrofit interface (GET v2/list)
└── res/
    ├── layout/   activity_main.xml, fragment_photo_gallery.xml, list_item_gallery.xml
    ├── menu/     fragment_photo_gallery.xml        (Search + Clear Search)
    └── drawable/ ic_search.xml
```

---

## Tech stack

| Area | Library | Version |
|---|---|---|
| Language | Kotlin | (set by the Android Gradle Plugin) |
| UI | Material 3, AppCompat, RecyclerView, ViewBinding | (from the project template) |
| Networking | Retrofit, converter-moshi | 2.9.0 |
| JSON | Moshi (`moshi-kotlin`) | 1.15.0 |
| Async | Kotlin Coroutines, Flow, StateFlow | 1.8.1 |
| Images | Coil | 2.6.0 |
| Persistence | Jetpack DataStore (Preferences) | 1.1.1 |
| Architecture | ViewModel, Lifecycle, Fragment KTX | 2.8.6 / 1.8.5 |

---

## Getting started

**Requirements:** Android Studio (recent version), an emulator or phone with **internet access**.

1. Open the project folder in Android Studio (**File → Open**).
2. Wait for Gradle to sync.
3. Choose a device and press **Run ▶**.

The app needs the `INTERNET` permission, which is already declared in the manifest. The minimum SDK is set in `app/build.gradle.kts`.

---

## Using the app

1. The app opens to a grid of photos.
2. Tap the **magnifier** in the top bar, type an author's name (for example `Alejandro`), and press the search key on the keyboard.
3. The grid shows only photos by matching authors.
4. Close the app completely and reopen it. The filter and search text are **still there** (saved by DataStore).
5. Tap **⋮ → Clear Search** to see all photos again.
6. With no internet, the app shows an error message and a **Retry** button.

---

## Notes and design decisions

- **Thumbnails:** the API's `download_url` points to full-size originals (up to 5000 px wide), which are far too heavy for a grid of 100 photos. The grid loads 300×300 thumbnails built from the photo `id`. `download_url` is still mapped in `GalleryItem` with `@Json(name = "download_url")`.
- **Single download:** the photo list is downloaded once per app start and filtered locally.
- **Activity type:** `MainActivity` extends `AppCompatActivity`, because a `FragmentContainerView` declared in XML needs a `FragmentActivity`.
- **Moshi:** uses reflection (`KotlinJsonAdapterFactory`). If it fails on a very new Kotlin version, switch to code generation (`moshi-kotlin-codegen` with KSP). `GalleryItem` is already annotated for it.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| Grid stays empty | Check the emulator has internet and the `INTERNET` permission is in the manifest. |
| Crash: *PreferencesRepository must be initialized* | The manifest `<application>` needs `android:name=".PhotoGalleryApplication"`. |
| Two app bars appear | The theme parent must end in `.NoActionBar`. |
| Build error mentioning `package` in the manifest | Remove any `package="..."` attribute; the namespace lives in `build.gradle.kts`. |

---

## Credits

- Photos and API: [Lorem Picsum](https://picsum.photos) (photos from [Unsplash](https://unsplash.com)).
- Course material: *Android Programming: The Big Nerd Ranch Guide*, 5th edition, Chapters 20 and 21.
- Module: CSIQ 6823 Advanced Mobile Development.

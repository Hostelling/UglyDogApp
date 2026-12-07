# Ugly Dog App - Android Frontend

The native Android frontend for the Ugly Dog App, built with Kotlin, Jetpack components, Material Design 3, Volley networking, and Picasso image rendering.

## Architecture & Activities

- **`SplashActivity`**: Launcher activity featuring a animated shaking paw icon and automatic transition to the login/register screen after 3 seconds.
- **`LoginOrRegister`**: Handles user authentication and account registration (`POST /api/login` and `POST /api/register`), with email and password validation and an extended Volley request timeout policy (15 seconds).
- **`HomeScreenActivity`**: Main dashboard presenting options to submit a photo, browse ugly dogs for voting, view the leaderboard, and log out (`POST /api/logout`).
- **`SubmitPhotoActivity`**: Allows users to enter a dog name, pick an image from the device gallery (validated with a 5 MB file size limit), preview the image using Picasso, and upload it via multipart form-data to `POST /api/pets`.
- **`BrowseUglyDogsActivity`**: Implements the pairwise voting game ("Which dog is more Ugly"), fetching pet pairs via `GET /api/pets` and recording votes via `POST /api/pets/vote` using Picasso for image rendering.

## XML Layouts & Design

- **`splash_screen.xml`**: Animated startup branding screen.
- **`login_screen.xml`**: Clean email and password input fields with rounded Material Design buttons.
- **`home_screen.xml`**: Dashboard layout featuring custom typography, a dog hero illustration, navigation buttons, and a bottom-left logout button.
- **`submit_photo.xml`**: Photo submission form with dog name input, image preview container, submit button, and back navigation.
- **`browse_ugly_dogs.xml`**: Side-by-side photo comparison layout with voting buttons and back navigation.

## Networking & Backend Integration

- **Volley**: Handles all asynchronous HTTP requests with robust retry policies and error parsing.
- **Picasso**: Efficiently loads and caches remote pet images from server URLs.
- **Backend Base URL (`BASE`)**:
  - For Android Emulator: `http://10.0.2.2:3001/api`
  - For physical devices: Computer's local LAN IP address (e.g., `http://192.168.x.x:3001/api`).

## Build & Run

1. Ensure the Node.js backend server is running in the `Backend` directory (`npm run dev`).
2. Open this Android project in Android Studio.
3. Run the app on an Android Emulator or physical device.

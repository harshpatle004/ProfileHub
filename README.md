
# ProfileHub

ProfileHub is a native Android application that displays user profiles fetched from a REST API. The application is developed using Kotlin, XML, and MVVM architecture.

## Features

- Fetch user profiles from REST API.
- Display users using RecyclerView.
- Display profile images, names, email addresses, and user IDs.
- Pagination with 5 users per page.
- Previous and Next page navigation.
- Dynamic page counter.
- Pull-to-refresh functionality.
- Image loading and caching using Glide.
- Loading indicators during API requests.
- Network error handling with retry functionality.
- Custom application launcher icon.

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Kotlin | Programming language |
| XML | User interface |
| MVVM | Application architecture |
| Retrofit | REST API integration |
| OkHttp | HTTP client |
| Gson | JSON deserialization |
| Glide | Image loading and caching |
| RecyclerView | User listing |
| DiffUtil | Efficient list updates |
| Coroutines | Asynchronous operations |
| StateFlow | UI state management |
| ViewBinding | Accessing XML views |
| SwipeRefreshLayout | Pull-to-refresh |
| Material Components | UI components |

## API Integration

The application uses the ReqRes REST API to fetch user information.

**Base URL:**

https://reqres.in/

**Endpoint:**

GET /api/users?page=1&per_page=5

### Query Parameters

| Parameter | Description |
|-----------|-------------|
| page | Current page number |
| per_page | Number of users per page (5) |

The API provides user IDs, first names, last names, email addresses, profile images, and pagination information.

## Application Architecture

The application follows the MVVM (Model-View-ViewModel) architecture to maintain separation of concerns and improve code maintainability.

- Model: Represents user data and API responses.
- View: Displays user information and handles user interactions.
- ViewModel: Manages UI state and application logic.
- Repository: Handles communication between the ViewModel and API service.

### Data Flow

```text
MainActivity
     |
UserViewModel
     |
UserRepository
     |
Retrofit / ApiService
     |
ReqRes REST API
```

## Project Structure

```text
com.harsh.profilehub
|
|-- data
|   |-- model
|   |   |-- User.kt
|   |   |-- UserResponse.kt
|   |
|   |-- remote
|   |   |-- ApiService.kt
|   |   |-- RetrofitClient.kt
|   |
|   |-- repository
|       |-- UserRepository.kt
|
|-- ui
|   |-- adapter
|   |   |-- UserAdapter.kt
|   |
|   |-- home
|       |-- UserViewModel.kt
|       |-- UserViewModelFactory.kt
|       |-- UserUiState.kt
|
|-- MainActivity.kt
```

## Pagination

The application fetches five users per page.

- The Next button loads the next available page.
- The Previous button loads the previous page.
- The page counter displays the current and total pages.
- Navigation buttons are disabled when their respective page is unavailable.
- A progress indicator is displayed while fetching a page.

## Pull to Refresh

SwipeRefreshLayout allows users to refresh the current page by swiping down on the user list.

The refreshed data replaces the existing list to prevent duplicate records.

## Error Handling

The application handles common API and network errors, including:

- Internet connection failures.
- API access errors.
- Server errors.
- Rate limit errors.
- Empty user lists.

Users can retry failed requests without restarting the application.

## How to Run

1. Clone the repository.

```bash
git clone https://github.com/harshpatle004/ProfileHub.git
```

2. Open the project in Android Studio.
3. Allow Gradle synchronization to complete.
4. Connect an Android device or start an emulator.
5. Build and run the application.

An active internet connection is required. ReqRes API access may require an API key depending on its access policy.

## Android Configuration

- Language: Kotlin
- Minimum SDK: 26
- Target SDK: 37
- Compile SDK: 37
- Build System: Gradle Kotlin DSL

## Developer

**Harsh Patle**

Android Developer

GitHub: https://github.com/harshpatle004

## Project Purpose

This application was developed as part of an Android development machine test to demonstrate REST API integration, MVVM architecture, pagination, RecyclerView, image loading, and UI state management.

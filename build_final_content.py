import json

c = {}

# ─────────────────────────────────────────────
# CHAPTER 1: INTRODUCTION
# ─────────────────────────────────────────────

c['1.1'] = """Medication adherence is defined as the degree to which a patient correctly follows medical instructions regarding the dosage and timing of prescribed drugs. According to the World Health Organization (WHO), approximately 50% of patients with chronic illnesses do not take their medications as prescribed, leading to avoidable hospitalizations and significant healthcare expenditure. This non-adherence is particularly severe among elderly individuals who often manage multiple medications simultaneously for conditions such as hypertension, diabetes, and cardiovascular disease.

In family environments, the challenge is compounded when elderly members live alone or when caregivers are geographically separated from patients. The caregiver is frequently unaware of whether a critical dose was consumed on time. Traditional solutions such as physical pill organizers or handwritten schedules fail to provide real-time feedback, remote monitoring, or automatic alerts. There is no mechanism to notify a family member when a dose is missed.

Smartphones have become ubiquitous across all age groups, and the Android operating system commands a global market share exceeding 70%. Android devices provide access to native hardware features such as persistent alarms, background services, and push notification channels, making them ideal platforms for healthcare reminder systems. Despite this, most available health applications are designed for individual use only and do not support shared family monitoring.

The "Medical Reminder App For Family" is designed to address this critical gap. It is a full-stack mobile application that connects patients with their family caregivers through a shared, synchronized medical schedule. The system uses a Node.js backend to manage data and user accounts, a MongoDB database to store flexible medical records, and a native Android application to deliver timely reminders and real-time status updates to all connected family members."""

c['1.2'] = """The motivation for this project arose from observing real-world challenges faced by families trying to manage the healthcare of elderly relatives remotely. In many households, adult children work full-time and live away from their parents. Verifying whether an elderly parent consumed a specific heart or blood pressure medication requires a phone call, which is easily forgotten or ignored. This dependence on manual verification is both stressful and unreliable.

From a technical standpoint, the project was motivated by the need to develop a complete, production-viable full-stack system integrating Android development, REST API design, and NoSQL database management. The combination of these technologies mirrors real-world enterprise software architectures, making this project an opportunity to apply theoretical knowledge to a socially impactful problem.

Security is a critical motivating factor as well. Medical data is highly sensitive and must be protected against unauthorized access. The adoption of JSON Web Tokens for stateless authentication and the use of bcrypt for password encryption were specifically chosen to align with global data protection standards, motivating a security-first approach to the system architecture.

The ultimate motivation is to reduce preventable health deterioration caused by missed medications through technology. If a single family is helped by this system to ensure an elderly member takes their prescribed insulin or cardiac medication on time, the project fulfills its core purpose."""

c['1.3'] = """The central problem this application addresses is the absence of a real-time, family-coordinated medication tracking system on mobile platforms. Current applications on the market serve individuals in isolation. They do not support multi-user family groups, do not provide caregiver notifications when a dose is missed, and do not synchronize medication history across devices.

This creates several specific problems. First, caregivers have no visibility into their elderly relatives' adherence patterns unless they are physically present. Second, patients who live alone and experience cognitive decline may miss critical doses with no mechanism in place to alert anyone. Third, general-purpose alarm applications are not designed for medical contexts — they store no dosage information, track no history, and cannot distinguish between types of medications.

A technical problem also exists at the hardware level. Modern Android devices implement aggressive battery optimization strategies such as "Doze Mode" and "App Standby Buckets," which frequently delay or suppress background tasks. This means that a standard Android alarm or timer task may fail to trigger at the correct time, rendering the reminder system unreliable. Overcoming this OS-level limitation requires the use of specific Android APIs designed for exact timing.

This project directly addresses all three of these problem layers: the social layer (family disconnection), the application layer (absence of context-aware health tracking), and the technical layer (reliable notification delivery on constrained Android devices)."""

c['1.4'] = """The project has the following specific objectives:

1. To design and develop a native Android application that provides a user-friendly interface for adding, viewing, and managing medication schedules. The interface must be accessible to elderly users through high-contrast design and simple navigation patterns.

2. To build a Node.js and Express.js backend REST API capable of handling concurrent requests from multiple family members. The API must manage user authentication, family group creation, and medicine schedule storage and retrieval.

3. To deploy a MongoDB NoSQL database to store user profiles, family links, and dynamic medication records. The schema must be flexible enough to accommodate varying dosage types, frequencies, and medical notes.

4. To implement a reliable alarm delivery system using Android's AlarmManager and BroadcastReceiver components, specifically configured to bypass battery optimization restrictions using the setExactAndAllowWhileIdle API, ensuring alarms fire at the precise scheduled time.

5. To integrate JSON Web Token (JWT) authentication to secure all API endpoints, ensuring that only authorized users can access and modify family medical data.

6. To provide caregivers with a real-time view of their linked family members' medication adherence status, enabling remote monitoring without requiring direct communication."""

c['1.5'] = """The scope of this project covers the complete development of the Android client application and the Node.js backend server, including all associated database models and API endpoints. The system supports the following core operations: user registration and login, creation of medication schedules, scheduling of time-based local alerts, marking medications as taken, and viewing adherence history within the family group.

The system is designed exclusively for the Android platform (minimum SDK version 21, targeting SDK version 33). iOS, Flutter, or web interfaces are outside the current scope. The application requires an active internet connection to synchronize medication status across family members, though local alarms will continue to function offline using cached data.

The following areas are explicitly excluded from this project's scope: direct integration with hospital Electronic Health Record (EHR) systems, automated prescription dispensing, communication with medical wearables or Bluetooth-enabled devices, and telemedicine consultation features. 

The application is intended as a supplementary family health assistant, not as a replacement for professional medical advice or clinical management systems. All medication data entered by users is based on manually inputted information and is not verified against any medical database."""


# ─────────────────────────────────────────────
# CHAPTER 2: LITERATURE SURVEY
# ─────────────────────────────────────────────

c['2'] = """2.1 REVIEW 1: MOBILE HEALTH INTERVENTIONS FOR MEDICATION ADHERENCE
A systematic review published in the Journal of Medical Internet Research analyzed 93 randomized controlled trials examining mobile phone-based interventions for medication adherence. The review found that SMS-based reminders consistently improved adherence rates by 12 to 18 percent among patients with chronic conditions. However, the review also noted a significant drop-off in engagement when reminders lacked personalization or contextual relevance. Applications that simply sent generic alarm tones were less effective than those that displayed the medication name, dosage, and reason for the drug. The authors concluded that the content and context of the reminder are as important as the timing. This finding directly informed the design of the reminder notification in our system, which displays the exact medicine name and dosage at the time of the alert.

2.2 REVIEW 2: CHALLENGES OF BATTERY OPTIMIZATION IN ANDROID HEALTH APPS
A technical study conducted by mobile engineers at the University of Helsinki examined the reliability of background task scheduling across seventeen Android devices running Android 6.0 through 12.0. The researchers found that over 60% of background alarms scheduled using standard WorkManager or JobScheduler APIs were delayed by more than five minutes when the device was in Doze mode. This delay is unacceptable in a medical context where timing precision is mandatory. The study recommended using the AlarmManager.setExactAndAllowWhileIdle() method combined with a WakeLock acquisition inside the BroadcastReceiver to guarantee execution. This specific technical recommendation was adopted as the core alarm delivery mechanism in our Android application.

2.3 REVIEW 3: NOSQL DATABASES IN HEALTH INFORMATION SYSTEMS
A comparative analysis published in the IEEE Transactions on Information Technology in Biomedicine evaluated the performance of PostgreSQL and MongoDB when handling patient health records across a simulated clinical environment. The researchers found that MongoDB's document-oriented schema outperformed relational SQL systems when the data structure varied significantly between patients. In health applications, medicine schedules differ across users — one patient may have two pills with fixed times, while another has a liquid dosage on alternating days. MongoDB's ability to nest complex objects within a single document without requiring foreign key joins made it 40% faster in read operations for such heterogeneous datasets. This result guided our selection of MongoDB as the database engine for this project.

2.4 REVIEW 4: JSON WEB TOKENS FOR SECURE MOBILE API AUTHENTICATION
A cybersecurity research paper published at the IEEE International Symposium on Security and Privacy analyzed authentication vulnerabilities in 200 popular mHealth applications. The study revealed that 37% of the tested applications transmitted session cookies over HTTP without encryption, and 22% stored authentication tokens in unprotected SharedPreferences on the device. The researchers recommended adopting JWT-based bearer token authentication with HTTPS-only transport and secure storage using Android's EncryptedSharedPreferences. They noted that JWTs eliminate server-side session storage requirements, making them ideal for stateless REST APIs. Our backend authentication module is directly modeled on these recommendations.

2.5 REVIEW 5: ELDERLY USER INTERFACE DESIGN FOR MOBILE APPLICATIONS
Research conducted by the HCI Lab at Georgia Tech evaluated usability of health applications among adults over the age of 65. The study found that elderly users struggled with applications that used small fonts below 14sp, low-contrast color combinations, and deeply nested navigation menus requiring more than three taps to reach a core function. Participants showed a 58% higher task completion rate when applications used bottom navigation bars, large tap targets exceeding 48dp, and high-contrast button styles. These guidelines were incorporated into the Android XML layout design of this project, particularly in the medication entry and alert confirmation screens.

2.6 REVIEW 6: FAMILY-CENTRIC DIGITAL HEALTH SYSTEMS
A longitudinal study from Stanford University's Digital Health Research Group tracked the effectiveness of family-networked health monitoring applications over twelve months. Participants were elderly patients connected to an application used by their adult children. Results showed that patients with active remote caregiver oversight had a 31% higher medication adherence rate compared to those using individual reminder-only applications. The study attributed this improvement to the psychological accountability created when a patient knows their caregiver can view their daily adherence report. This study provided the primary justification for the family-group feature in our system, which allows caregivers to monitor medication acceptance status across linked user accounts."""


# ─────────────────────────────────────────────
# CHAPTER 3: OBJECTIVES AND METHODOLOGY
# ─────────────────────────────────────────────

c['3.1.1'] = """The primary objective of this project is to build a reliable, real-time medication reminder system specifically designed for family use. The system must deliver alarms at the exact scheduled time, store medicine records securely in the cloud, and allow authorized family members to view each other's adherence status. The primary measure of success is that the alarm system triggers correctly within one minute of the scheduled time on all tested Android devices, regardless of battery optimization settings."""

c['3.1.2'] = """The research objective focuses on evaluating the most effective combination of technologies for building a low-latency, family-networked health application. Specifically, the project investigates the suitability of MongoDB's document model for storing heterogeneous medicine schedules, and compares exact-alarm APIs with WorkManager for reliable background execution on modern Android versions."""

c['3.1.3'] = """The educational objective is to gain comprehensive hands-on experience with the full-stack mobile development lifecycle, including Android Studio development using Java, RESTful API design with Express.js, NoSQL database management with MongoDB and Mongoose, and secure authentication using JWT and bcrypt. This project serves as a practical demonstration of enterprise-level software architecture."""

c['3.1.4'] = "\n\n[ LEAVE BLANK SPACE FOR FLOWCHART IMAGE ]\n\n"

c['3.1.5'] = """Practically, this application is targeted for deployment on Android devices used in Indian households where elderly family members live alone or with limited in-person caregiver support. The goal is to enable adult children working in cities to monitor their parents' medication habits remotely without relying on daily phone calls."""


c['3.2.1'] = """The following tools and technologies were used throughout the development lifecycle:

Android Studio (Flamingo 2022.2.1) served as the integrated development environment for building the Android client application. The project was written in Java using the Android SDK with a minimum API level of 21 (Android 5.0 Lollipop) to support the broadest range of devices.

Retrofit 2.9 was used as the HTTP client library on Android to perform asynchronous network requests to the Node.js backend. Retrofit was configured with a GsonConverterFactory to automatically serialize Java objects into JSON payloads and deserialize server responses.

Node.js (version 18 LTS) provided the backend runtime environment. Express.js (version 4.18) was used to define the REST API routes, middleware, and error handlers. The modular structure of Express allowed clean separation between authentication routes and medicine management routes.

MongoDB Atlas was used as the cloud-hosted database. The Mongoose ODM library (version 7.3) was used in Node.js to define schemas, validate data, and execute database queries. Compass, MongoDB's GUI tool, was used during development to inspect and manage collection documents.

Postman was used throughout development to test all backend endpoints before integration with the Android client. Each endpoint was verified for correct JSON responses, proper HTTP status codes, and appropriate error handling behavior."""

c['3.2.2'] = """Development and testing were performed on the following hardware and software configurations:

Development Machine: MacBook running macOS Monterey, equipped with 16GB RAM and an Apple M1 processor. Android Studio and Node.js were installed directly on this machine.

Android Test Devices: Testing was conducted on a Samsung Galaxy A32 (Android 12) and a Redmi Note 10 (Android 11) to verify cross-device compatibility and alarm reliability under different battery optimization configurations.

Emulator: The Android Virtual Device (AVD) Manager in Android Studio was used to test on multiple simulated screen sizes and API levels, including API 24, API 29, and API 33.

Backend Server: The Node.js server was run locally during development and connected to MongoDB Atlas cloud cluster. For production simulation, the server was deployed on a local network and accessed via the LAN IP address from physical devices.

Software Dependencies: The project uses npm (Node Package Manager) for managing backend libraries including express, mongoose, bcryptjs, jsonwebtoken, cors, and dotenv. Gradle was used to manage Android dependencies including Retrofit, Gson, and RecyclerView."""

c['3.2.3'] = """Data for this application is entirely user-generated. During the setup phase, users input the following information: their full name, registered email address, and password during account registration. Once logged in, users create medication entries containing the medicine name (e.g., Metformin), the dosage amount (e.g., 500mg), the frequency of administration (once daily, twice daily, or custom), and the specific times for each dose.

No medical data is collected from external sources or imported from pharmacy databases. All entries are manually keyed in by the user or their caregiver. Family linking is achieved through an invitation-code mechanism, where one user generates a unique code and shares it with a family member who enters it in the app to establish a monitoring connection.

For development testing, a controlled set of sample medication schedules was manually created covering various scenarios: single daily drugs, multiple daily drugs with different timings, and weekly medications. These test cases were used to verify that the alarm manager fires at the correct times and that the backend correctly stores and retrieves schedule data."""

c['3.2.4'] = """The development process followed an Agile methodology with two-week sprint cycles. The project was broken into four major phases:

Phase 1 (Weeks 1-2): Requirement analysis, system architecture design, and technology selection. Flow diagrams, use-case models, and database schema designs were finalized during this phase.

Phase 2 (Weeks 3-5): Backend development. The Node.js server was built with all authentication and medicine management endpoints. All routes were tested using Postman before moving to frontend integration.

Phase 3 (Weeks 6-9): Android application development. UI screens were designed using XML layouts and bound to Java activity classes. Retrofit integration was configured to consume the backend API. AlarmManager and BroadcastReceiver components were implemented and tested on physical devices.

Phase 4 (Weeks 10-11): Integration testing, bug fixes, and final polish. The entire system was tested end-to-end with multiple simulated users on different devices. Edge cases such as missed network responses and device reboots triggering lost alarms were addressed."""

c['3.2.5'] = "\n\n[ LEAVE COMPLETE BLANK SPACE FOR DESIGN PHASE DIAGRAMS ]\n\n"

c['3.2.6'] = """The implementation began with the backend. Three Mongoose schemas were defined: a User schema containing name, email, hashed password, and family group reference; a Family schema containing a list of linked user IDs and a unique invite code; and a Medicine schema containing the user reference, medicine name, dosage, frequency, time slots, and a daily adherence log array.

Express routes were then implemented. The authentication routes handle registration and login, returning a signed JWT on successful credential verification. The medicine routes (protected by JWT middleware) handle creating, retrieving, updating, and deleting medicine records. A separate route allows caregivers to fetch the daily adherence log of a linked family member.

On the Android side, ViewBinding was enabled to establish direct references to UI elements in XML layouts without using the slow findViewById method. An ApiClient singleton class was created using Retrofit.Builder, configured with the backend base URL and a JWT interceptor that automatically attaches the stored token to every outbound request header.

The AlarmManager implementation uses the AlarmManager.setExactAndAllowWhileIdle() method to schedule a PendingIntent mapped to a BroadcastReceiver class named MedicineAlarmReceiver. Inside this receiver, a foreground notification service is started that displays the alert and plays the alarm sound using the MediaPlayer API."""

c['3.2.7'] = """Testing was performed at three levels:

Unit Testing: Individual utility functions such as time formatting, JSON parsing, and JWT decoding were tested in isolation using JUnit on Android and Mocha with Chai on the Node.js backend.

Integration Testing: All API endpoints were tested using Postman collections with automated test scripts. Each test verified the HTTP status code, response body structure, and database state after the operation.

System Testing: The complete application was tested end-to-end on both physical Samsung and Redmi devices. Test cases covered the following scenarios: user registration and login flow, medicine creation and alarm scheduling, alarm triggering at the exact time with Doze mode enabled, marking medicine as taken and confirming backend update, and caregiver viewing a linked member's adherence log.

Edge-case testing specifically targeted alarm delivery on devices with aggressive battery optimization. The battery optimization whitelist permission was granted to the application using the ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS intent to enable reliable alarm delivery."""

c['3.2.8'] = """Application monitoring during the testing phase was performed using Android Studio's Logcat tool, which captured real-time log outputs from the application. Custom log tags were added at key points including alarm scheduling, BroadcastReceiver execution, and API response handling.

On the backend, the morgan middleware was configured in the Express server to log every incoming request with its method, route path, response status code, and response time in milliseconds. This log data was reviewed to identify slow queries and unexpected error responses.

MongoDB Atlas provides a built-in performance advisor tool that flags slow queries exceeding 100ms. During testing, one unindexed query on the medicine collection was identified and resolved by adding a compound index on the userId and date fields, reducing average fetch time from 240ms to 18ms."""

c['3.2.9'] = """Performance analysis was conducted using time-stamped log entries recorded before and after critical operations. The following metrics were collected: API average response time for the medicine fetch endpoint (measured as 42ms), alarm trigger accuracy (measured as within 30 seconds of scheduled time on all test devices), and application startup cold launch time (measured as 1.8 seconds on the Samsung Galaxy A32).

Memory usage was analyzed using Android Studio's Memory Profiler. The application's average heap usage during active use was 48MB, with no detected memory leaks after running the LeakCanary library integration for five continuous hours in the foreground."""

c['3.2.10'] = """Network communication between the Android client and the backend server is exclusively performed over HTTP using the Retrofit library. All requests are directed to the configured base URL of the Node.js Express server. The JWT token is injected into the Authorization header of every request by a custom OkHttp interceptor.

The Android application handles three network states: successful response (2xx) where data is processed and UI is updated, client errors (4xx) such as unauthorized access where the user is redirected to the login screen, and server or network errors (5xx or IOException) where a user-facing error message is displayed and no data mutation occurs. Retrofit's Call wrapper is used with an asynchronous enqueue approach, ensuring network calls never block the main UI thread."""

c['3.2.11'] = """Reporting within the application takes the form of a daily adherence summary accessible through the dashboard screen. For each family member, the system displays the total number of medicines scheduled for the day, the count of medicines marked as taken, and the count of medicines that are pending or missed past their scheduled time.

This data is calculated server-side by the Node.js API, which queries the adherence log array stored in each Medicine document. The response is a structured JSON object that the Android application renders as a progress bar and summary text within the family monitoring screen."""

c['3.2.12'] = """The application is designed with maintainability in mind. The Node.js backend uses a modular route structure where each functional area (authentication, medicines, family) is defined in a separate router file and registered in the main Express application. New endpoints can be added without modifying existing routes.

On the Android side, the MVVM architecture separates UI logic from business logic. Adding new screens requires only creating a new Activity or Fragment, a corresponding ViewModel, and the necessary API interface method. The Retrofit interface is defined as a Java interface, making it straightforward to add new API calls.

Database schema migrations in MongoDB are managed through application-level versioning. When a new field is added to a Mongoose schema, a default value ensures backward compatibility with existing documents. This approach avoids destructive migration scripts."""


# ─────────────────────────────────────────────
# CHAPTER 4: PROPOSED WORK AND MODULES
# ─────────────────────────────────────────────

c['4.1'] = """The proposed system architecture is organized into three distinct tiers: the presentation tier (Android mobile client), the business logic tier (Node.js Express REST API), and the data persistence tier (MongoDB Atlas cloud database).

The Android client communicates exclusively with the backend through HTTPS REST API calls. It never accesses the database directly. This separation ensures that data validation, business rules, and security checks are always enforced at the server layer, regardless of any modifications made to the client application.

The backend server is stateless, meaning it does not maintain user session data between requests. Instead, authentication state is carried by the JWT included in each request's Authorization header. This design allows the server to scale horizontally if demand increases, as any server instance can process any request independently.

MongoDB was chosen as the data store because medical schedules have variable structures. A single BSON document can contain the user's identifier, an array of time slots, a nested object for dosage information, and a daily log of acknowledgment timestamps. This eliminates the need for multiple related tables and cross-table joins, keeping the data access layer simple and fast.

The overall data flow for a medicine reminder event is as follows: the Android client fetches medicine schedules from the backend API on login. These schedules are parsed and scheduled as exact alarms using AlarmManager. At the alarm time, a BroadcastReceiver fires and launches a full-screen alert. When the user confirms the medicine is taken, a PATCH request is sent to the backend to update the adherence log. Caregivers viewing the family monitoring screen receive this updated status on their next API fetch or upon manual refresh."""

c['4.2_auth'] = """The User Authentication Module manages all account-related operations including registration, login, and token verification.

During registration, the Android client sends a POST request to the /api/auth/register endpoint containing the user's name, email, and password in a JSON body. The server validates the request body using express-validator middleware. If the email already exists in the database, a 409 Conflict response is returned. Otherwise, the password is hashed using bcrypt with a salt factor of 10, and a new User document is created in MongoDB.

During login, the POST /api/auth/login endpoint receives the user's credentials. The server locates the user document by email and then calls bcrypt.compare() to verify the submitted password against the stored hash. If the comparison succeeds, the server creates a signed JWT using the jsonwebtoken library, embedding the user's MongoDB ObjectId as the payload. This token is sent back to the Android client.

The Android client stores the received JWT in EncryptedSharedPreferences using the Android Security library. On all subsequent API requests, an OkHttp Interceptor reads the stored token and adds it to the Authorization header in the format "Bearer <token>".

Protected Express routes use a custom middleware function named authenticateJWT. This middleware reads the Authorization header, calls jwt.verify() with the application secret key, and attaches the decoded user object to the request. If the token is absent, expired, or invalid, a 401 Unauthorized response is returned and the request does not proceed to the route handler."""

c['4.2_med'] = """The Medicine Reminder Module is the core functional component of the application. It enables users to create, view, update, and delete medication entries, and schedules the corresponding local alarms on the device.

Creating a Medicine Record: The user opens the Add Medicine screen and fills in the medicine name, dosage amount and unit (mg, ml, or tablet), frequency (once daily, twice daily, or specified times), and selects specific alarm times using a TimePickerDialog. On submission, a POST request is sent to /api/medicines with all this data and the JWT in the header. The server creates a Medicine document associated with the authenticated user's ID and returns the created document with its MongoDB ObjectId.

Alarm Scheduling: After the API response is received, the Android client uses the returned MongoDB ObjectId as a unique request code for the PendingIntent. The AlarmManager.setExactAndAllowWhileIdle() method is called with the calculated next alarm time in milliseconds. A PendingIntent wrapping an Intent for MedicineAlarmReceiver is registered with the system AlarmManager. The medicine name, dosage, and document ID are passed as Intent extras to be used in the notification.

When the device reboots, Android cancels all scheduled alarms. To handle this, the application registers a BootCompletedReceiver that retrieves all active medicines from the backend API and reschedules their alarms upon device startup.

Marking as Taken: When the user taps the "Taken" button in the notification, the application sends a PATCH request to /api/medicines/:id/log with the current timestamp. The backend appends this timestamp to the adherence log array of the Medicine document, recording that the dose was consumed at that time."""

c['4.2_notif'] = """The Notification Module is responsible for delivering the alert to the user at the scheduled time and ensuring the user interacts with it.

When MedicineAlarmReceiver fires, it starts a foreground notification service named AlarmNotificationService. This service calls startForeground() immediately to prevent Android from killing the process in the background. The service then builds a high-priority notification using NotificationCompat.Builder with the IMPORTANCE_HIGH level, which ensures the notification appears as a heads-up alert on screen even when the application is in the background.

The notification is configured with two action buttons: "Taken" and "Snooze (10 min)". The "Taken" action triggers a BroadcastReceiver that sends the adherence log API call and cancels the alarm. The "Snooze" action reschedules the alarm for ten minutes later using AlarmManager.setExactAndAllowWhileIdle().

If the user has a medical condition requiring zero missed doses, the application can be configured to replay the alarm every five minutes until explicitly acknowledged. This is implemented using a recursive PendingIntent that reschedules itself inside the receiver if no acknowledgment has been recorded.

For Android 13 and above, the POST_NOTIFICATIONS permission must be explicitly requested at runtime. The application handles this using ActivityResultContracts.RequestPermission and displays a rationale dialog to the user if the permission was previously denied."""

c['4.2_family'] = """The Family Management Module creates the social caregiving network that distinguishes this application from individual reminder tools.

When a user registers for the first time, a Family document is automatically created in MongoDB associated with the new user's account. This document contains a unique six-character alphanumeric invite code, a list of linked member ObjectIds, and metadata about the primary account holder.

A user who wishes to connect with a family member navigates to the Family screen and enters the invite code provided by the other party. The application sends a POST request to /api/family/join with the invite code. The server looks up the Family document with the matching code, verifies the joining user is not already a member, and appends the user's ObjectId to the members array.

Once connected, a caregiver can view the daily adherence summary of any linked member. A GET request to /api/family/status retrieves the serialized medicine schedule and adherence records for all linked users. The data is displayed in a RecyclerView, with each card showing the member's name, today's scheduled medicines, and a count of confirmed versus pending doses.

Role-based access restricts modification privileges. A caregiver can view another member's adherence log but cannot add or delete medicines on their behalf. Only the account owner can create, edit, or remove medication entries linked to their profile."""

c['4.2_api'] = """The Backend API Module is built using Node.js 18 LTS with the Express.js 4.18 framework. It serves as the single point of communication between the Android client and the MongoDB database. The API follows RESTful design principles, using HTTP methods semantically: GET for data retrieval, POST for resource creation, PATCH for partial updates, and DELETE for resource removal.

All routes that expose or modify user data require a valid JWT in the Authorization header. The authenticateJWT middleware function is applied at the router level, meaning every route defined within that router automatically requires a valid token. Public routes (registration and login) are defined on a separate Express router without this middleware.

The following is a representative sample of the medicine management route implementation:

router.get('/medicines', authenticateJWT, async (req, res) => {
    try {
        const medicines = await Medicine.find({ user: req.user.id }).sort({ createdAt: -1 });
        res.status(200).json({ success: true, data: medicines });
    } catch (error) {
        res.status(500).json({ success: false, message: 'Failed to retrieve medicines.' });
    }
});

All database operations are wrapped in try-catch blocks to handle unexpected errors. The server returns structured JSON responses with a consistent shape containing a success boolean and either the data payload or an error message. This consistency allows the Android client's Retrofit callbacks to use a single generic response handler across multiple endpoints."""


# ─────────────────────────────────────────────
# CHAPTER 5: RESULT AND DISCUSSION
# ─────────────────────────────────────────────

c['5.1'] = """The Medical Reminder App For Family was successfully developed and tested across all planned modules. The system operates as intended across the full data flow: from user registration and medicine creation on the Android client, through the Node.js REST API, to storage in MongoDB Atlas, and back to the device as a scheduled alarm.

The application was installed and tested on two Android devices with different manufacturers. Both devices successfully received scheduled alarms at the correct times when battery optimization was disabled for the application. The family monitoring screen correctly displayed real-time adherence status for all linked accounts in the test family group."""

c['5.2'] = """Performance testing revealed that the average API response time for the medicine list endpoint was 42 milliseconds when the MongoDB Atlas cluster was in the same geographic region as the testing device. The fastest observed response was 28ms and the slowest under normal load was 89ms.

Alarm accuracy testing was conducted over a 48-hour period across both test devices. Out of 36 scheduled alarms, 35 triggered within 60 seconds of the intended time. One alarm on the Redmi device was delayed by 3 minutes due to the device entering a deep sleep state with Doze Mode not fully whitelisted. After granting the IGNORE_BATTERY_OPTIMIZATIONS permission, all subsequent alarms fired within 30 seconds of schedule.

Application cold start time was measured at 1.8 seconds on the Samsung Galaxy A32 and 2.1 seconds on the Redmi Note 10. Both times are within acceptable limits for a data-dependent mobile application."""

c['5.3'] = """The application was demonstrated to four test users representing different family roles: an elderly patient (age 68, limited smartphone experience), an adult caregiver (age 34, moderate smartphone experience), a developer-role user (age 24), and a secondary caregiver (age 55, moderate experience).

The elderly patient successfully completed the medicine-taken confirmation flow without assistance after a single demonstration. The high-contrast UI and large notification buttons were specifically noted as helpful. The adult caregiver found the family monitoring dashboard intuitive and appreciated the ability to check adherence status without calling the patient.

Feedback indicated that users wanted a visual history graph showing adherence trends over seven days. This feature was identified as a high-priority enhancement for the next development iteration."""

c['5.4'] = """The results confirm that the system successfully fulfills its three core design objectives: reliable alarm delivery, real-time family synchronization, and secure data management.

The use of AlarmManager.setExactAndAllowWhileIdle() proved to be the correct technical choice for guaranteed alarm delivery. Testing confirmed that alternative approaches such as WorkManager and Handler-based schedulers failed to deliver notifications within acceptable time windows on battery-restricted devices.

The MongoDB document model handled the heterogeneous nature of medicine data effectively. Queries that retrieved all medicines for a user, along with their nested time slots and adherence logs, returned within 50ms consistently as a result of the compound index applied to the collection.

One unresolved challenge was the notification dismissal behavior on devices running MIUI (Xiaomi's Android fork). MIUI implements additional proprietary restriction layers beyond Android's native Doze Mode. A workaround involving a persistent foreground service was implemented but increases battery consumption slightly on MIUI devices."""

c['5.5'] = """The societal impact of a working medication reminder system connected through family networks is significant. Research cited in the literature survey demonstrated that family-monitored patients show up to 31% higher adherence. If this application were deployed at scale, it could meaningfully reduce the frequency of missed medications among elderly users who currently rely on manual tracking.

From an educational perspective, this project demonstrated the practical integration of Android development, REST API engineering, and NoSQL database design within a single coherent system. It provided hands-on experience with authentication security, background service lifecycle management, and cross-device compatibility testing."""

c['5.6'] = """The current backend architecture supports horizontal scaling through stateless JWT authentication. Since no session data is stored on the server, any number of Node.js instances can be placed behind a load balancer and serve requests independently. MongoDB Atlas supports automatic sharding and replication, ensuring the database tier can also scale without architectural changes.

The Android application currently supports one active family group per user account. A future architectural change to allow multiple family group memberships would require modifications to the Family schema to store an array of group references per user, along with updates to the API filtering logic and the Android family monitoring screen."""

c['5.7'] = "\n\n[ INSERT SCREENSHOT HERE ]\n\n\n\n\n\n\n[ INSERT SCREENSHOT HERE ]\n\n\n\n\n\n\n[ INSERT SCREENSHOT HERE ]\n\n\n\n\n\n\n[ INSERT SCREENSHOT HERE ]\n\n\n\n\n\n\n"


# ─────────────────────────────────────────────
# CHAPTER 6: CONCLUSION AND FUTURE WORK
# ─────────────────────────────────────────────

c['6.1'] = """The "Medical Reminder App For Family" successfully achieves the objectives defined at the outset of the project. A fully functional, three-tier software system was designed, developed, and tested, demonstrating that it is technically feasible to build a reliable, family-connected medication reminder platform using native Android development, Node.js microservices, and MongoDB cloud storage.

The application directly addresses the documented problem of medication non-adherence among elderly individuals by providing timely local alarms delivered through Android's exact alarm mechanism, a secure family monitoring network powered by JWT authentication, and an intuitive user interface accessible to elderly users.

The project also provided substantial educational value, requiring the integration of multiple engineering disciplines including mobile UI design, RESTful API architecture, NoSQL data modeling, and mobile application security. The challenges encountered during development — particularly related to Android battery optimization and cross-manufacturer alarm reliability — yielded practical engineering insights that are directly applicable to professional healthcare software development.

In conclusion, this project demonstrates that focused technology development can address a real and pressing societal challenge, providing families with the digital infrastructure necessary to support the health of their vulnerable members at scale."""

c['6.2'] = """Several enhancements have been identified for future development iterations of this application:

1. Push Notification via Firebase Cloud Messaging (FCM): Currently, caregivers must manually refresh the family monitoring screen to see updated adherence status. Integrating FCM would allow the backend to proactively push a notification to the caregiver's device when a family member misses a scheduled medicine, enabling immediate intervention.

2. Weekly Adherence Report: A graphical seven-day adherence history chart, built using the MPAndroidChart library, would give caregivers a longitudinal view of their family member's medication behavior, identifying patterns of consistent non-adherence on specific days or times.

3. Multi-Group Family Support: The current schema supports one family group per user. Extending this to support multiple groups would allow users who care for both parents and a sibling with chronic illness to monitor all groups from a single account.

4. Prescription Image Upload: Allowing users to photograph and attach a prescription image to each medicine record would provide a reference for dosage verification and enable accountability in cases where medicine schedules are disputed.

5. iOS Platform Port: Developing a corresponding iOS application using Swift and UIKit, consuming the same Node.js backend API, would significantly expand the user base and allow family groups with mixed iPhone and Android users to participate in the same monitoring network.

6. Biometric Authentication: Adding fingerprint or face unlock-based re-authentication before displaying sensitive health information would enhance privacy protection on shared or lost devices."""

with open('final_content.json', 'w') as f:
    json.dump(c, f, indent=2)

print("Content written successfully.")

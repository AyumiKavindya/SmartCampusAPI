#Smart Campus Sensor & Room Management API

## Overview
This project is a RESTful API created for the University Smart Campus
initiative utilizing Apache Tomcat 9 and JAX-RS (Jersey 2.32. The API manages 
Rooms and Sensors across the campus, allowing facilities managers to track 
temperature, CO2, occupancy and other sensor data.It is constructed utilizing 
in-memory data structures (ConcurrentHashMap) for storage in accordance 
with REST architectural principles. 


### Resource Hierarchy
- **Rooms** — Physical spaces on campus (e.g. LIB-301)
- **Sensors** — Devices deployed inside rooms (e.g. TEMP-001)
- **Sensor Readings** — Historical data recorded by each sensor

### API Base URL
http://localhost:8080/SamrtCampusAPI/api/v1

### Key Features
- Full Room management (Create, Read, Delete)
- Sensor registration with room validation
- Sensor filtering by type using query parameters
- Historical sensor reading management
- Sub-resource locator pattern for readings
- Custom exception mappers (409, 422, 403, 500)
- Request and response logging filter

---

## How to Build and Run

### Prerequisites
- Java 11
- Apache NetBeans IDE 17 or higher
- Apache Tomcat 9
- Maven 3.x
- Postman (for testing)

### Step 1 — Clone the Repository
Download or clone the project from GitHub:
git clone https://github.com/AyumiKavindya/SmartCampusAPI.git

### Step 2 — Open in NetBeans
1. Open Apache NetBeans
2. Click File → Open Project
3. Navigate to the cloned folder
4. Select SamrtCampusAPI and click Open

### Step 3 — Add Apache Tomcat
1. Click the Services tab in NetBeans
2. Right-click Servers → Add Server
3. Select Apache Tomcat or TomEE
4. Browse to your Tomcat installation folder
5. Enter username and password
6. Click Finish

### Step 4 — Build the Project
1. Right-click the project SamrtCampusAPI
2. Click Clean and Build
3. Wait for BUILD SUCCESS in the Output panel

### Step 5 — Run the Project
1. Right-click the project SamrtCampusAPI
2. Click Run
3. Wait for the browser to open automatically
4. The server is running when you see JSON at:
   http://localhost:8080/SamrtCampusAPI/api/v1

---


## API Endpoints

| Method | Endpoint                              | Description                 |
|--------|---------------------------------------|-----------------------------|
| GET    | /api/v1                               | Discovery endpoint          |
| GET    | /api/v1/rooms                         | Get all rooms               |
| POST   | /api/v1/rooms                         | Create a new room           |
| GET    | /api/v1/rooms/{roomId}                | Get a specific room         |
| DELETE | /api/v1/rooms/{roomId}                | Delete a room               |
| GET    | /api/v1/sensors                       | Get all sensors             |
| POST   | /api/v1/sensors                       | Create a new sensor         |
| GET    | /api/v1/sensors/{sensorId}            | Get a specific sensor       |
| GET    | /api/v1/sensors?type=X                | Filter sensors by type      |
| GET    | /api/v1/sensors/{sensorId}/readings   | Get all readings            |
| POST   | /api/v1/sensors/{sensorId}/readings   | Add a new reading           |



## Sample curl Commands

### 1. Discovery Endpoint
curl -X GET http://localhost:8080/SamrtCampusAPI/api/v1

### 2. Create a Room
curl -X POST http://localhost:8080/SamrtCampusAPI/api/v1/rooms \
-H "Content-Type: application/json" \
-d "{\"id\":\"LIB-301\",\"name\":\"Library Quiet Study\",\"capacity\":50}"

### 3. Create a Sensor
curl -X POST http://localhost:8080/SamrtCampusAPI/api/v1/sensors \
-H "Content-Type: application/json" \
-d "{\"id\":\"TEMP-001\",\"type\":\"Temperature\",\"status\":\"ACTIVE\",\"currentValue\":22.5,\"roomId\":\"LIB-301\"}"

### 4. Filter Sensors by Type
curl -X GET "http://localhost:8080/SamrtCampusAPI/api/v1/sensors?type=Temperature"

### 5. Add a Sensor Reading
curl -X POST http://localhost:8080/SamrtCampusAPI/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d "{\"value\":25.5}"

### 6. Delete a Room
curl -X DELETE http://localhost:8080/SamrtCampusAPI/api/v1/rooms/LIB-301

### 7. Get All Readings for a Sensor
curl -X GET http://localhost:8080/SamrtCampusAPI/api/v1/sensors/TEMP-001/readings

---


## Report: Answers to Coursework Questions

### Part 1.1: Project & Application Configuration.

**Question:** In your report, explain the default lifecycle of a JAX-RS Resource class. Is a
new instance instantiated for every incoming request, or does the runtime treat it as a
singleton? Elaborate on how this architectural decision impacts the way you manage and
synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.

**Answer:** 
When an HTTP request comes in, JAX-RS automatically makes a new instance of a resource class.
This is called a request-scoped lifecycle. This means that instance variables inside resource 
classes can't be shared between requests and can't be used to store data safely.

This choice of architecture has a big effect on how to handle in-memory data 
structures. Because each request gets a new resource instance, any 
data stored as instance variables would be lost when the request is done. 
The DataStore class uses static ConcurrentHashMap fields that are shared by all 
instances and all requests to fix this. We use ConcurrentHashMap instead of a 
regular HashMap because multiple requests can come in at once. ConcurrentHashMap 
has thread-safe operations that stop race conditions and data corruption 
when multiple threads read and write at the same time.

We can also make a resource class a singleton by adding the @Singleton annotation. 
In this case, one instance will handle all requests. In that case, regular ways to sync, 
like synchronized blocks, would be needed to keep the shared state safe.


### Part 1.2: The “Discovery” Endpoint.

**Question:** Why is the provision of “Hypermedia” (links and navigation within responses)
considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach
benefit client developers compared to static documentation?

**Answer:**
HATEOAS is a sign of advanced RESTful design because it lets APIs describe themselves 
and find their way around. A HATEOAS-compliant API doesn't make clients know about all 
the available endpoints ahead of time. Instead, it puts links in its responses 
that lead the client to related resources and actions they can take.
For instance, when a client calls GET /api/v1, the discovery endpoint 
sends back links to /api/v1/rooms and /api/v1/sensors. This means that the 
client doesn't have to hardcode these URLs; they are found automatically by the API.

This method helps client developers in a number of ways. First, it makes the 
client and server less dependent on each other because the client follows links 
instead of typing in URLs by hand. Second, if the server changes the structure 
of a URL, clients that follow hypermedia links will automatically find the new paths 
without needing to change any code. Third, it cuts down on the need for a lot of 
outside documentation because the API documents itself through its responses. 
On the other hand, static documentation quickly becomes out of date and needs to be 
manually synchronized with the actual API implementation.




### Part 2.1: Room Resource Implementation.

**Question:** When returning a list of rooms, what are the implications of returning only
IDs versus returning the full room objects? Consider network bandwidth and client side
processing.

**Answer:**
There are two design options for returning a list of rooms: returning just the 
IDs of the rooms or returning the full room objects with all their fields.

When the list is long or when clients have limited bandwidth, like on mobile devices, 
returning only IDs makes the payload much smaller, which is a good thing. But it makes 
clients make more requests to get the details of each room, which slows down the network 
and adds more round trips.

Returning full objects gives you all the information in one request, which speeds things up 
and makes the client-side logic easier. But it makes the payload bigger, which can be a 
waste of space if clients only need some of the data.

In this implementation, full room objects are returned because the list is expected
to be small in a campus environment and the additional data provides immediate value
without requiring follow-up requests.


### Part 2.2: Room Deletion & Safety Logic.

**Question:** Is the DELETE operation idempotent in your implementation? Provide a detailed
justification by describing what happens if a client mistakenly sends the exact same DELETE
request for a room multiple time.

**Answer:**
The DELETE operation in this implementation is considered idempotent. 
Idempotency refers to a situation where executing the same multiple times 
results in the same outcomes as executing it once. In this API, when a DELETE 
request is made for an existing room, it is successfully removed and the server 
responds with a 200 OK status. If the same DELETE request is repeated the room is no 
longer present in the HashMap, so the server returns a 404 Not Found response. 
Although the response codes differ between the first and subsequent requests the 
state of the server remains unchanged after the initial deletion as the room is 
already removed. Therefore, this behavior meets the definition of idempotency since 
repeated requests do not further modify the resource. Additionally, this approach helps 
prevent issues caused by duplicate requests. For instance, if a client resends a DELETE 
request due to a network problem the second request does not produce any unintended 
effects and simply returns a 404 response.




### Part 3.1: Sensor Resource & Integrity.

**Question:** We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on
the POST method. Explain the technical consequences if a client attempts to send data in
a different format, such as text/plain or application/xml. How does JAX-RS handle this
mismatch?

**Answer:**
The JAX-RS runtime is informed by the @Consumes(MediaType.APPLICATION_JSON) annotation 
that only requests with an application/json Content-Type header is accepted by the POST method.
JAX-RS will not match the incoming request to the annotated method if a client transmits data in a 
different format, such as text/plain or application/xml. Rather, without even calling the resource 
method, the runtime will automatically return an HTTP 415 Unsupported Media Type response. 
Before the method is called, the JAX-RS framework takes care of everything.

By enforcing stringent content type validation at the framework level, this behavior 
shields the application from unexpected or corrupted data types.
Additionally, it gives API users consistent and unambiguous error reporting, assisting 
them in promptly identifying and fixing integration problems.


### Part 3.2: Filtered Retrieval & Search.

**Question:** You implemented this filtering using @QueryParam. Contrast this with an alternative
design where the type is part of the URL path (e.g., /api/vl/sensors/type/CO2). Why
is the query parameter approach generally considered superior for filtering and searching
collections?

**Answer:**
For a number of reasons, it is generally accepted that using @QueryParam to filter collection 
resources is preferable to embedding the filter value in the URL route.
Semantically, query parameters allow for optional collection filtering, searching, and sorting. 
For instance, GET /api/v1/sensors?type=CO2 makes it very evident that type is an optional filter 
used on the collection of sensors. All sensors are returned if no type parameter is supplied, 
which is anticipated and natural behavior.
On the other hand, it is semantically improper to use a route parameter like GET /api/v1/sensors/type/CO2, 
which implies that type/CO2 is a distinct resource with its own identity. Additionally, 
unless a different endpoint is specified, it is difficult to obtain every sensor without the filter.
Additionally, query parameters—such as type=CO2&status=ACTIVE—support several simultaneous filters 
more neatly than path-based filtering and becomes deeply nested and difficult to read.




### Part 4.1: The Sub-Resource Locator Pattern.

**Question:** Discuss the architectural benefits of the Sub-Resource Locator pattern. How
does delegating logic to separate classes help manage complexity in large APIs compared
to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller
class?

**Answer:**
The Sub-Resource Locator pattern assigns a distinct dedicated class the task of managing 
nested resource paths. When the path /sensorId/readings are accessed, the locator function of the 
SensorResource class in this API returns an instance of SensorReadingResource.
There are various architectural advantages to this layout. In order to make the code easier to 
comprehend, test, and maintain on its own, it first isolates concerns by keeping reading-related logic in its own class. 
Secondly, it keeps the primary SensorResource class from growing into an overly large controller. 
Third, because SensorReadingResource might theoretically be utilized by several parent resources, 
if necessary, the pattern encourages reusability. Fourth, it guarantees that every class has a single, distinct goal, 
which is consistent with the software engineering Single Responsibility Principle.
Putting all of the logic in one class would result in a monolithic controller that is challenging to 
use and change in large APIs with numerous nested resources.




### Part 5.2: Dependency Validation.

**Question:** Why is HTTP 422 often considered more semantically accurate than a standard
404 when the issue is a missing reference inside a valid JSON payload?

**Answer:**
The HTTP 404 Not Found error indicates that the server was unable to locate the requested resource URL. 
When the endpoint itself is nonexistent, it is suitable.
When a client sends a legal JSON payload to a valid endpoint, but the payload contains a reference to 
an invalid resource, HTTP 422 Unprocessable Entity is more semantically accurate. When a client attempts 
to create a sensor using this API with a roomId that doesn't exist, the request URL is OK and the JSON is syntactically correct; 
the logical content of the request is the issue.  In this instance, returning 404 would be deceptive since it 
implies that the API endpoint could not be located, which is untrue. Returning 422 makes it very evident that the server comprehended the request, 
was able to parse the JSON, but was unable to process it due to a semantic validation failure—more precisely, 
a broken reference to a room that does not exist.


### Part 5.4: The Global Safety Net.

**Question:** From a cybersecurity standpoint, explain the risks associated with exposing
internal Java stack traces to external API consumers. What specific information could an
attacker gather from such a trace?

**Answer:**
There are serious cybersecurity vulnerabilities when internal Java stack traces are made available to external API users. 
Initially, stack traces show the application's internal package and class hierarchy, 
such as com.smartcampus.resource.RoomResource provides a thorough codebase map for attackers to target.
Secondly, they reveal the library and framework versions being utilized, like Tomcat 9.0.100 or Jersey 2.32. To 
find exploitable security holes, attackers can cross-reference these versions with publicly available CVE vulnerability databases.
Third, stack traces can be leveraged to create targeted attacks like SQL injection, path traversal, or denial of service 
attacks by revealing internal file paths, database connection strings, configuration information, and logic flow. 
By catching all Throwable instances and returning just a generic 500 Internal Server Error message, the global ExceptionMapper 
in this API mitigates this risk and guarantees that no internal information is disclosed to external customers.


### Part 5.5: API Request & Response Logging Filters.

**Question:** Why is it advantageous to use JAX-RS filters for cross-cutting concerns like
logging, rather than manually inserting Logger.info () statements inside every single resource
method?

**Answer:**
For a number of reasons, it is better to use JAX-RS filters for cross-cutting issues like logging 
rather than manually putting Logger.info () statements into each resource method.
First, filters adhere to the separation of concerns principle. Logging is an infrastructure 
behavior that shouldn't be combined with resource methods' business logic.
Second, without altering the current resource classes, filters are automatically applied to each request and response. 
The developer doesn't need to remember to write logging code when a new endpoint is created because it is automatically logged.
Third, it is simpler to change the logging behavior in one location when logging is centralized in a filter. 
For instance, rather than modifying each resource method, altering the log format or log level 
just necessitates upgrading the filter class.
Fourth, manually adding logging statements to each method results in uneven logging throughout the API and is prone to errors. 
Uniform logging behavior across all endpoints is ensured by a filter.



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
git clone https://github.com/YOUR_USERNAME/SamrtCampusAPI.git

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

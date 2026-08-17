# User Maintenance

User Maintenance is a lightweight web application that allows users to execute predefined maintenance scripts through a web interface.

The application is configuration-driven. Menu entries, descriptions, documentation and allowed scripts are managed through an external JSON configuration file.

No application redeployment is required when functions are added, removed or modified.

---

# Features

- Web-based user interface
- WildFly compatible
- Tomcat compatible
- Servlet-based backend
- Configuration-driven menu structure
- Dynamic configuration loading
- External configuration file
- External script directory
- Script execution through REST API
- Script whitelist based on configuration
- RFC 5424 compliant logging
- Daily log files
- Automatic cleanup of old log files
- Configurable log retention period

---

# Architecture

```text
Browser
    |
    v
Servlet Container
(WildFly / Tomcat)
    |
    +-- /api/test
    |
    +-- /api/config
    |
    +-- /api/execute
    |
    +-- ConfigService
    |
    +-- ScriptService
    |
    +-- LogService
            |
            +-- Python Scripts
```

---

# Supported Containers

The application has been tested with:

- WildFly 41
- Tomcat 10+
- Tomcat 11+

Because the application uses the Jakarta Servlet API instead of Jakarta REST (JAX-RS), no application server specific features are required.

---

# Directory Structure

Default directory structure:

```text
/opt/usermaintenance
├── config
│   └── config.json
├── scripts
│   ├── UserInfo.py
│   └── ...
└── logs
```

---

# Configuration

## Default Behavior

If no property is provided, the application automatically uses:

```text
/opt/usermaintenance
```

Configuration file:

```text
/opt/usermaintenance/config/config.json
```

Script directory:

```text
/opt/usermaintenance/scripts
```

Log directory:

```text
/opt/usermaintenance/logs
```

---

## Optional Home Directory Override

The root directory can be overridden using:

```bash
-Dusermaintenance.home=/custom/path
```

Example:

```bash
-Dusermaintenance.home=/Users/juergen/MyRepositories/Lufthansa/Tracking/usermaintenance
```

The application then automatically uses:

```text
/custom/path/config/config.json
/custom/path/scripts
/custom/path/logs
```

---

## Log Retention

Default:

```text
10 days
```

Override:

```bash
-Dusermaintenance.log.retention.days=30
```

---

# Configuration File

Example:

```json
{
  "options": [
    {
      "name": "Please select",
      "id": "1",
      "description": "Select a task to view its description and documentation.",
      "documentation": "This program serves as a tool for users to carry out actions independently within the user context.",
      "script": ""
    },
    {
      "name": "User Info",
      "id": "2",
      "description": "Generates a user report.",
      "documentation": "Generates a user report.",
      "script": "UserInfo.py"
    }
  ]
}
```

---

# Menu Sorting

Menu entries are sorted automatically by the numeric value of:

```json
"id"
```

The user interface displays IDs with leading zeros:

```text

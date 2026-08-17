#!/usr/bin/env python3

import getpass
import os
import platform
import socket
from datetime import datetime

print("===================================")
print(" User Maintenance - User Info")
print("===================================")
print()

print(f"Timestamp : {datetime.now()}")
print(f"User      : {getpass.getuser()}")
print(f"Hostname  : {socket.gethostname()}")
print(f"Platform  : {platform.platform()}")
print(f"Python    : {platform.python_version()}")
print(f"Home      : {os.path.expanduser('~')}")

print()
print("Script executed successfully.")

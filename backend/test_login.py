import requests
import json

url = "http://localhost:8081/api/auth/login"
headers = {"Content-Type": "application/json"}
data = {"phone": "16578956589", "password": "123456"}

response = requests.post(url, headers=headers, data=json.dumps(data))
print("Status code:", response.status_code)
print("Response:", response.text)
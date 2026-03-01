import urllib.request
import json
import ssl

url = "https://epathogen.phac-aspc.gc.ca/api/pathogens"

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

try:
    req = urllib.request.Request(url, headers={'Accept': 'application/json'})
    with urllib.request.urlopen(req, context=ctx) as response:
        data = json.loads(response.read().decode())
        print("Total records:", len(data))
        if len(data) > 0:
            print("Sample record:")
            print(json.dumps(data[0], indent=2))
except Exception as e:
    print("Error:", e)

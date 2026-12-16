import base64
import contextlib
import io
import json
from pathlib import Path
import runpy
import unittest

ROOT=Path(__file__).resolve().parents[2]

class ToolsTest(unittest.TestCase):
    def test_credentials_use_identical_database_passwords_and_decodable_hmac_key(self):
        tool=runpy.run_path(str(ROOT/"deploy/prepare_credentials.py"))
        output=io.StringIO()
        with contextlib.redirect_stdout(output):tool["main"]()
        resources=json.loads(output.getvalue())["items"]
        credentials=resources[0]["stringData"]
        for resource in resources[1:]:
            service=resource["metadata"]["name"].removesuffix("-db")
            self.assertEqual(resource["stringData"]["password"],credentials[f"{service}-db-password"])
            self.assertEqual(resource["stringData"]["username"],f"{service}_service")
        key=credentials["jwt-secret-base64"]
        self.assertEqual(base64.b64decode(key,validate=True),base64.urlsafe_b64decode(key))
        self.assertGreaterEqual(len(base64.b64decode(key)),32)
        self.assertTrue(all(resource["metadata"]["namespace"]=="recruiting-lab" for resource in resources))

    def test_metrics_units_are_normalized(self):
        tool=runpy.run_path(str(ROOT/"experiments/collect_resources.py"))
        self.assertEqual(tool["cpu"]("25m"),25)
        self.assertEqual(tool["cpu"]("1.5"),1500)
        self.assertEqual(tool["memory"]("256Mi"),268435456)
        self.assertEqual(tool["memory"]("1Gi"),1073741824)
        self.assertEqual(tool["memory"]("500M"),500000000)

if __name__=="__main__":unittest.main()

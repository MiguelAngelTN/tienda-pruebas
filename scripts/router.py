#!/usr/bin/env python3
"""Router mínimo: reenvía :8080 al puerto del slot activo (blue/green)."""
import sys
import urllib.request
from http.server import BaseHTTPRequestHandler, HTTPServer

TARGET = f"http://localhost:{sys.argv[1]}"


class Proxy(BaseHTTPRequestHandler):
    def do_GET(self):
        try:
            with urllib.request.urlopen(TARGET + self.path) as r:
                body = r.read()
                self.send_response(r.status)
                self.send_header("Content-Type", r.headers.get("Content-Type", "text/plain"))
        except urllib.error.HTTPError as e:
            body = e.read()
            self.send_response(e.code)
            self.send_header("Content-Type", e.headers.get("Content-Type", "text/plain"))
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


HTTPServer(("0.0.0.0", 8080), Proxy).serve_forever()

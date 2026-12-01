"""Teste HTTP manual, independente de Maven. Execute com a API em funcionamento."""
import json
import sys
import uuid
from urllib.error import HTTPError
from urllib.parse import urlencode
from urllib.request import Request, urlopen

BASE = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:8080').rstrip('/')

def call(path, body=None, expected=200):
    headers = {'Content-Type': 'application/json'} if body is not None else {}
    req = Request(BASE + path, data=json.dumps(body).encode() if body is not None else None, headers=headers)
    try:
        with urlopen(req, timeout=15) as resp:
            status, raw, response_headers = resp.status, resp.read(), resp.headers
    except HTTPError as exc:
        status, raw, response_headers = exc.code, exc.read(), exc.headers
    if status != expected:
        raise AssertionError(f'{path}: esperado {expected}, obtido {status}: {raw[:500]!r}')
    print(f'OK {status} {path}')
    return raw, response_headers

def main():
    raw, _ = call('/hello')
    assert raw.decode() == 'Hello from Quarkus REST'
    token = str(uuid.uuid4())
    name = 'Caneca Smoke ' + token
    raw, headers = call('/rewards', {'name': name, 'points': 150}, 201)
    created = json.loads(raw)
    assert isinstance(created['id'], int) and created['id'] > 0
    assert headers['Location'].endswith('/rewards/' + str(created['id']))
    raw, _ = call('/rewards/' + str(created['id']))
    assert json.loads(raw) == created
    call('/rewards/-1', expected=404)
    call('/rewards', {'name': '', 'points': 0}, 400)
    raw, _ = call('/rewards?' + urlencode({'name': 'CANECA SMOKE ' + token}))
    assert json.loads(raw) == [created]
    raw, _ = call('/rewards?' + urlencode({'name': str(uuid.uuid4())}))
    assert json.loads(raw) == []
    print('Contrato HTTP verificado. A recompensa de teste permanece no banco do laboratório.')

if __name__ == '__main__':
    main()

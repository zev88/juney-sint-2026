#!/usr/bin/env bash
set -euo pipefail

build=webApp/build/dist/wasmJs/productionExecutable
site=webApp/build/cloudflare

rm -rf "$site"
cp -r "$build" "$site"
rm -f "$site"/*.map

for file in "$site"/*.wasm "$site"/*.js; do
    perl -0777 -pi -e 's/zev88/jsint/g; s/sebas/juney/g' "$file"
done
perl -0777 -pi -e 's{\n//# sourceMappingURL=\S+}{}g' "$site"/*.js

if grep -r -a -l -i -E 'zev88|sebas' "$site"; then
    echo "The site above still names its creator." >&2
    exit 1
fi
echo "Site ready in $site"

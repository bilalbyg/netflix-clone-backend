#!/usr/bin/env bash
# Downloads Creative Commons sample films from the Blender Foundation (720p, ~1.4 GB in total).
# The videos are NOT committed: sample-videos/ is in .gitignore.
#
# Attribution (CC BY): (c) copyright Blender Foundation | www.blender.org
#   Big Buck Bunny (2008), Sintel (2010), Tears of Steel (2012)
set -euo pipefail

TARGET_DIR="$(cd "$(dirname "$0")/.." && pwd)/sample-videos"
mkdir -p "$TARGET_DIR"

# name | url (Blender now serves most files as .zip archives holding one video)
VIDEOS=(
  "big-buck-bunny|https://download.blender.org/peach/bigbuckbunny_movies/big_buck_bunny_720p_h264.mov.zip"
  "sintel|https://download.blender.org/durian/movies/Sintel.2010.720p.mkv.zip"
  "tears-of-steel|https://download.blender.org/demo/movies/ToS/tears_of_steel_720p.mov"
)

extract_single_file() { # <zip> <destination>
  python3 - "$1" "$2" <<'PY'
import sys, zipfile, shutil
zip_path, dest = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(zip_path) as z:
    entry = max((i for i in z.infolist() if not i.is_dir()), key=lambda i: i.file_size)
    with z.open(entry) as src, open(dest, "wb") as out:
        shutil.copyfileobj(src, out)
PY
}

for item in "${VIDEOS[@]}"; do
  name="${item%%|*}"
  url="${item#*|}"
  source_name="${url##*/}"
  source_name="${source_name%.zip}"
  file="$TARGET_DIR/$name.${source_name##*.}"

  if [[ -f "$file" ]]; then
    echo "Already present: $file"
    continue
  fi

  echo "Downloading $url"
  curl -fL --retry 3 -o "$file.download" "$url"
  if [[ "$url" == *.zip ]]; then
    extract_single_file "$file.download" "$file"
    rm "$file.download"
  else
    mv "$file.download" "$file"
  fi
done

echo "Done. Videos are in $TARGET_DIR"

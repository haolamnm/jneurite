#!/bin/bash

mkdir -p notes
declare -a pages=(
    "Arch_Linux"
    "Linux_kernel"
    "Microsoft_Windows"
    "Systemd"
    "Transmission_Control_Protocol"
    "User_Datagram_Protocol"
    "Secure_Shell"
    "Firewall_(computing)"
    "Buffer_overflow"
    "Rust_(programming_language)"
)

echo "Downloading CLEAN text from Wikipedia..."

for page in "${pages[@]}"; do
    echo -n "Fetching: $page ... "

    # 1. Fetch JSON from API (Ask for plain text, no intro-limit)
    json=$(curl -s "https://en.wikipedia.org/w/api.php?action=query&format=json&titles=$page&prop=extracts&explaintext=1")

    # 2. Use Python to parse the JSON safely and extract the content
    #    (Standard 'json' library handles the nested format automatically)
    echo "$json" | python3 -c "import sys, json; data = json.load(sys.stdin); page = next(iter(data['query']['pages'].values())); print(page.get('extract', ''))" > "notes/$page.txt"

    echo "Saved."
done

echo "Done! Clean data saved in ./notes/"

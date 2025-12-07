$destDir = "notes"
New-Item -ItemType Directory -Force -Path $destDir | Out-Null

$pages = @(
    "Arch_Linux",
    "Linux_kernel",
    "Microsoft_Windows",
    "Systemd",
    "Transmission_Control_Protocol",
    "User_Datagram_Protocol",
    "Secure_Shell",
    "Firewall_(computing)",
    "Buffer_overflow",
    "Rust_(programming_language)"
)

Write-Host "Downloading CLEAN text from Wikipedia..." -ForegroundColor Cyan

foreach ($page in $pages) {
    Write-Host -NoNewline "Fetching: $page ... "

    $url = "https://en.wikipedia.org/w/api.php?action=query&format=json&titles=$page&prop=extracts&explaintext=1"

    # Fetch and Parse JSON automatically
    $response = Invoke-RestMethod -Uri $url -Method Get

    # Extract content (PSObject navigation makes this easy)
    # Note: The page ID is dynamic (e.g., 12345), so we use .PSObject.Properties to grab the first value
    $pagesObj = $response.query.pages
    $pageContent = $pagesObj.PSObject.Properties | Select-Object -First 1 | ForEach-Object { $_.Value.extract }

    # Save as UTF-8
    $output = Join-Path $destDir "$page.txt"
    $pageContent | Out-File -FilePath $output -Encoding utf8

    Write-Host "Saved." -ForegroundColor Green
}

Write-Host "Done! Clean data saved in .\notes\" -ForegroundColor Cyan

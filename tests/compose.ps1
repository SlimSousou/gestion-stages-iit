# Run against a fresh, isolated Compose project from the repository root.
param([ValidateRange(1024, 65535)][int]$Port = 18178)

$ErrorActionPreference = 'Stop'
$project = 'stages-check-' + [guid]::NewGuid().ToString('N').Substring(0, 10)
$previousPort = $env:APP_PORT
$env:APP_PORT = "$Port"
$baseUrl = "http://127.0.0.1:$Port"

function Invoke-StageCompose {
    docker compose -p $project @args
    if ($LASTEXITCODE -ne 0) { throw "Compose failed: $args" }
}

try {
    Write-Host "Testing isolated project $project"
    Invoke-StageCompose config --quiet
    Invoke-StageCompose up -d --build --wait --wait-timeout 180
    Invoke-StageCompose cp src/main/resources/tracking-demo.sql db:/tmp/tracking-demo.sql
    Invoke-StageCompose exec -T db psql -U stages -d stages -v ON_ERROR_STOP=1 -1 -f /tmp/tracking-demo.sql
    # Run the existing initializer on the newly inserted internship.
    Invoke-StageCompose up -d --force-recreate --no-deps --wait --wait-timeout 180 app
    node tests/tracking.cjs $Port
    if ($LASTEXITCODE -ne 0) { throw 'Chrome scenario failed' }

    Invoke-StageCompose down
    Invoke-StageCompose up -d --wait --wait-timeout 180
    $headers = @{ 'X-Demo-Actor' = 'STUDENT:1' }
    $root = "$baseUrl/api/v1/internships/1"
    $stage = Invoke-RestMethod -Uri $root -Headers $headers
    if ($stage.status -ne 'COMPLETED') { throw 'Stage status lost' }
    $steps = Invoke-RestMethod -Uri "$root/milestones" -Headers $headers
    if (@($steps | Where-Object status -eq 'APPROVED').Count -ne 2) { throw 'Approvals lost' }

    $counts = @{ 'progress-updates' = 1; deliverables = 1; meetings = 1; observations = 2 }
    foreach ($entry in $counts.GetEnumerator()) {
        $items = Invoke-RestMethod -Uri "$root/$($entry.Key)" -Headers $headers
        if ($items.Count -ne $entry.Value) { throw "Unexpected count for $($entry.Key)" }
    }
    $page = Invoke-WebRequest -UseBasicParsing -Uri "$baseUrl/admin/internships"
    if ($page.Content -notmatch 'COMPLETED') { throw 'SSR status missing' }
    Write-Host "PASS PostgreSQL persistence, SSR and CSR on $project"
} finally {
    $env:APP_PORT = $previousPort
    Invoke-StageCompose down
}

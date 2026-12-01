param([string]$BaseUrl = 'http://localhost:8080')

$ErrorActionPreference = 'Stop'
$createdCharacters = [System.Collections.Generic.List[long]]::new()
$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $repositoryRoot

function Assert-Result($condition, $message) {
    if (-not $condition) { throw $message }
}

function Request($method, $path, $body = $null) {
    $arguments = @{ Uri = "$BaseUrl$path"; Method = $method; SkipHttpErrorCheck = $true; TimeoutSec = 20 }
    if ($null -ne $body) {
        $arguments.ContentType = 'application/json'
        $arguments.Body = $body | ConvertTo-Json -Compress -Depth 5
    }
    $response = Invoke-WebRequest @arguments
    $data = if ([string]::IsNullOrWhiteSpace($response.Content)) { $null } else { $response.Content | ConvertFrom-Json }
    return @{ Status = $response.StatusCode; Data = $data; Headers = $response.Headers }
}

function Query-Database($sql) {
    $result = & docker compose exec -T postgres psql -U postgres -d d20codex -Atc $sql
    if ($LASTEXITCODE -ne 0) { throw "Database query failed: $sql" }
    return $result
}

try {
    $existingEquipment = Query-Database "select count(*) from equipment where external_id = 'longsword'"
    foreach ($path in @('/api/dnd/races', '/api/dnd/races/elf', '/api/dnd/classes',
            '/api/dnd/classes/fighter', '/api/dnd/equipment', '/api/dnd/equipment/longsword',
            '/api/dnd/equipment?name=longsword&category=weapon')) {
        $response = Request 'GET' $path
        Assert-Result ($response.Status -eq 200) "GET $path returned $($response.Status)"
    }

    $characterBody = @{ name = 'Smoke Test'; race = 'Elf'; characterClass = 'Fighter'; level = 1;
        strength = 10; dexterity = 10; constitution = 10; intelligence = 10; wisdom = 10; charisma = 10 }
    $first = Request 'POST' '/api/characters' $characterBody
    Assert-Result ($first.Status -eq 201) "Creating first character returned $($first.Status)"
    $firstId = [long]$first.Data.id
    $createdCharacters.Add($firstId)
    $second = Request 'POST' '/api/characters' $characterBody
    Assert-Result ($second.Status -eq 201) "Creating second character returned $($second.Status)"
    $secondId = [long]$second.Data.id
    $createdCharacters.Add($secondId)

    $characters = Request 'GET' '/api/characters'
    Assert-Result ($characters.Status -eq 200 -and @($characters.Data | Where-Object id -eq $firstId).Count -eq 1) 'Character list is incorrect'
    $character = Request 'GET' "/api/characters/$firstId"
    Assert-Result ($character.Status -eq 200 -and $character.Data.name -eq 'Smoke Test') 'Character lookup failed'
    $updatedCharacterBody = $characterBody.Clone()
    $updatedCharacterBody.name = 'Updated Smoke Test'
    $updatedCharacterBody.level = 2
    $updatedCharacter = Request 'PUT' "/api/characters/$firstId" $updatedCharacterBody
    Assert-Result ($updatedCharacter.Status -eq 200 -and $updatedCharacter.Data.name -eq 'Updated Smoke Test' -and $updatedCharacter.Data.level -eq 2) 'Character update failed'
    Assert-Result ((Query-Database "select name || ':' || level from characters where id = $firstId") -eq 'Updated Smoke Test:2') 'Character update was not persisted'
    $emptyExport = Request 'GET' "/api/characters/$firstId/export"
    Assert-Result ($emptyExport.Status -eq 200 -and @($emptyExport.Data.inventory).Count -eq 0) 'Empty inventory export failed'
    Assert-Result ($emptyExport.Headers['Content-Disposition'] -eq "attachment; filename=`"character-$firstId.json`"") 'Export filename is incorrect'
    Assert-Result ($emptyExport.Headers['Content-Type'] -match 'application/json') 'Export content type is incorrect'

    $firstPath = "/api/characters/$firstId/inventory-items"
    $secondPath = "/api/characters/$secondId/inventory-items"
    $newItem = Request 'POST' $firstPath @{ externalId = 'longsword'; quantity = 2 }
    Assert-Result ($newItem.Status -eq 201 -and -not $newItem.Data.equipped) 'First item was not created unequipped'
    $itemId = [long]$newItem.Data.id
    $equipmentId = [long]$newItem.Data.equipment.id
    $incremented = Request 'POST' $firstPath @{ externalId = 'longsword'; quantity = 3 }
    Assert-Result ($incremented.Status -eq 200 -and $incremented.Data.quantity -eq 5) 'Repeated addition did not increment quantity'
    $quantity = Request 'PUT' "$firstPath/$itemId/quantity" @{ quantity = 4 }
    Assert-Result ($quantity.Status -eq 200 -and $quantity.Data.quantity -eq 4) 'Quantity update failed'
    $equipped = Request 'PUT' "$firstPath/$itemId/equipped" @{ equipped = $true }
    Assert-Result ($equipped.Status -eq 200 -and $equipped.Data.equipped) 'Equipped update failed'
    Assert-Result ((Query-Database "select quantity || ':' || equipped from inventory_items where id = $itemId") -eq '4:true') 'Inventory update was not persisted'
    $firstList = Request 'GET' $firstPath
    Assert-Result ($firstList.Status -eq 200 -and @($firstList.Data).Count -eq 1) 'Inventory list is incorrect'

    $shared = Request 'POST' $secondPath @{ externalId = 'longsword'; quantity = 1 }
    Assert-Result ($shared.Status -eq 201 -and $shared.Data.equipment.id -eq $equipmentId) 'Equipment was duplicated'
    $secondItemId = [long]$shared.Data.id
    Assert-Result ((Query-Database "select count(*) from equipment where external_id = 'longsword'") -eq '1') 'Equipment row is not unique'
    Assert-Result ((Query-Database "select count(*) from inventory_items where equipment_id = $equipmentId") -eq '2') 'Inventory links are missing'
    $databaseStateBeforeExport = Query-Database "select (select count(*) from characters) || ':' || (select count(*) from equipment) || ':' || (select count(*) from inventory_items)"
    $export = Request 'GET' "/api/characters/$firstId/export"
    Assert-Result ($export.Status -eq 200 -and $export.Data.name -eq 'Updated Smoke Test' -and $export.Data.level -eq 2) 'Character export is incorrect'
    Assert-Result (@($export.Data.inventory).Count -eq 1 -and $export.Data.inventory[0].equipment.externalId -eq 'longsword' -and $export.Data.inventory[0].quantity -eq 4 -and $export.Data.inventory[0].equipped) 'Inventory export is incorrect'
    Assert-Result ((Query-Database "select (select count(*) from characters) || ':' || (select count(*) from equipment) || ':' || (select count(*) from inventory_items)") -eq $databaseStateBeforeExport) 'Export modified database rows'

    $invalid = Request 'POST' $firstPath @{ externalId = 'longsword'; quantity = 0 }
    Assert-Result ($invalid.Status -eq 400) 'Invalid quantity did not return 400'
    $missing = Request 'GET' '/api/characters/-1/inventory-items'
    Assert-Result ($missing.Status -eq 404) 'Missing character did not return 404'
    $missingExport = Request 'GET' '/api/characters/-1/export'
    Assert-Result ($missingExport.Status -eq 404 -and -not $missingExport.Headers.ContainsKey('Content-Disposition')) 'Missing export did not return 404 without attachment'
    $invalidExport = Request 'GET' '/api/characters/nope/export'
    Assert-Result ($invalidExport.Status -eq 400 -and -not $invalidExport.Headers.ContainsKey('Content-Disposition')) 'Malformed export ID did not return 400 without attachment'

    Assert-Result ((Request 'DELETE' "/api/characters/$firstId").Status -eq 204) 'Character deletion failed'
    Assert-Result ((Query-Database "select count(*) from inventory_items where character_id = $firstId") -eq '0') 'Deleted character kept inventory rows'
    Assert-Result ((Query-Database "select count(*) from inventory_items where character_id = $secondId") -eq '1') 'Other character lost its inventory'
    Assert-Result ((Request 'DELETE' "$secondPath/$secondItemId").Status -eq 204) 'Item deletion failed'
    Assert-Result ((Query-Database "select count(*) from equipment where id = $equipmentId") -eq '1') 'Shared equipment was deleted'

    Write-Output 'PASS: All 17 HTTP routes, JSON export and character/inventory persistence in PostgreSQL.'
} finally {
    foreach ($characterId in $createdCharacters) {
        try { $null = Request 'DELETE' "/api/characters/$characterId" } catch { Write-Warning "Could not clean up character $characterId" }
    }
    if ($existingEquipment -eq '0') {
        $null = Query-Database "delete from equipment where external_id = 'longsword' and not exists (select 1 from inventory_items where equipment_id = equipment.id)"
    }
    Pop-Location
}

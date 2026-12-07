$ErrorActionPreference = 'Stop'
foreach ($service in @('hrmseurekaserver','HrmsDatabase','hrmsPayroll','hrmsapigateway')) {
    Push-Location (Join-Path $PSScriptRoot $service)
    try {
        mvn clean package "-Djava.version=25" "-Dmaven.test.skip=true"
        if ($LASTEXITCODE -ne 0) { throw "Build failed: $service" }
    } finally { Pop-Location }
}

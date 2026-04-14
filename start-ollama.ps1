# Ollama 快速启动脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Ollama 启动助手" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Ollama 是否安装
Write-Host "1. 检查 Ollama 安装..." -ForegroundColor Yellow
try {
    $version = ollama --version 2>&1
    Write-Host "✓ Ollama 已安装: $version" -ForegroundColor Green
} catch {
    Write-Host "✗ Ollama 未安装，请访问 https://ollama.com 下载安装" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 检查 Ollama 服务是否运行
Write-Host "2. 检查 Ollama 服务状态..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:11434/api/tags" -Method Get -TimeoutSec 3 -ErrorAction Stop
    Write-Host "✓ Ollama 服务正在运行" -ForegroundColor Green
} catch {
    Write-Host "⚠ Ollama 服务未运行，正在启动..." -ForegroundColor Yellow
    Start-Process -FilePath "ollama" -ArgumentList "serve" -WindowStyle Hidden
    Write-Host "等待服务启动..." -ForegroundColor Gray
    Start-Sleep -Seconds 3
    
    # 再次检查
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:11434/api/tags" -Method Get -TimeoutSec 3 -ErrorAction Stop
        Write-Host "✓ Ollama 服务启动成功" -ForegroundColor Green
    } catch {
        Write-Host "✗ Ollama 服务启动失败，请手动运行: ollama serve" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""

# 列出已安装的模型
Write-Host "3. 已安装的模型:" -ForegroundColor Yellow
ollama list

Write-Host ""

# 检查所需模型
$requiredModel = "qwen3.5:0.8b"
Write-Host "4. 检查所需模型: $requiredModel" -ForegroundColor Yellow

$modelList = ollama list 2>&1
if ($modelList -match $requiredModel) {
    Write-Host "✓ 模型 '$requiredModel' 已安装" -ForegroundColor Green
} else {
    Write-Host "⚠ 模型 '$requiredModel' 未安装，正在下载..." -ForegroundColor Yellow
    Write-Host "这可能需要一些时间，请耐心等待..." -ForegroundColor Gray
    ollama pull $requiredModel
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ 模型下载完成" -ForegroundColor Green
    } else {
        Write-Host "✗ 模型下载失败" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   ✓ Ollama 准备就绪！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "现在可以：" -ForegroundColor White
Write-Host "1. 启动 Spring Boot 应用" -ForegroundColor Gray
Write-Host "2. 运行测试脚本: .\test-api.ps1" -ForegroundColor Gray
Write-Host ""

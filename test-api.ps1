# API 批量测试脚本
# 用于测试 OllamaController 中的两个聊天接口

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   API 批量测试开始" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 测试用例定义
$testCases = @(
    @{
        Name = "Ollama - 学习问题"
        Url = "$baseUrl/api/v1/ollama/chat"
        Prompt = "如何高效学习Java编程？"
    },
    @{
        Name = "Ollama - 数学问题"
        Url = "$baseUrl/api/v1/ollama/chat"
        Prompt = "请解释一下什么是微积分？"
    },
    @{
        Name = "Qwen - 情感安慰"
        Url = "$baseUrl/api/v1/qwen/chat"
        Prompt = "我今天工作很不开心"
    },
    @{
        Name = "Qwen - 日常对话"
        Url = "$baseUrl/api/v1/qwen/chat"
        Prompt = "你好呀，今天天气怎么样？"
    }
)

# 逐个执行测试
$successCount = 0
$failCount = 0

foreach ($test in $testCases) {
    Write-Host "----------------------------------------" -ForegroundColor Yellow
    Write-Host "测试: $($test.Name)" -ForegroundColor Green
    Write-Host "URL: $($test.Url)" -ForegroundColor Gray
    Write-Host "问题: $($test.Prompt)" -ForegroundColor Gray
    Write-Host ""
    
    try {
        # 构建请求参数
        $params = @{
            prompt = $test.Prompt
        }
        
        # 发送 GET 请求，设置更长的超时时间（300秒 = 5分钟）
        Write-Host "正在请求 AI 响应..." -ForegroundColor Cyan
        Write-Host "（首次请求可能需要加载模型，请耐心等待）" -ForegroundColor Gray
        $startTime = Get-Date
        
        # 使用 HttpWebRequest 以获得更好的超时控制
        $encodedPrompt = [System.Web.HttpUtility]::UrlEncode($test.Prompt)
        $uri = [System.Uri]::new("$($test.Url)?prompt=$encodedPrompt")
        Write-Host "请求 URL: $uri" -ForegroundColor Gray
        $request = [System.Net.HttpWebRequest]::Create($uri)
        $request.Method = "GET"
        $request.Timeout = 300000  # 300秒超时
        $request.ReadWriteTimeout = 300000
        
        # 显示等待动画
        $animation = @('|', '/', '-', '\')
        $frame = 0
        $asyncResult = $request.BeginGetResponse($null, $null)
        
        while (-not $asyncResult.IsCompleted) {
            Write-Host "`r等待响应... $($animation[$frame % 4])" -NoNewline -ForegroundColor Yellow
            Start-Sleep -Milliseconds 200
            $frame++
        }
        
        $response = $request.EndGetResponse($asyncResult)
        $reader = New-Object System.IO.StreamReader($response.GetResponseStream())
        $result = $reader.ReadToEnd()
        $reader.Close()
        $response.Close()
        
        $endTime = Get-Date
        
        # 计算响应时间
        $duration = ($endTime - $startTime).TotalSeconds
        
        Write-Host "`r✓ 请求成功" -ForegroundColor Green
        Write-Host "响应时间: $([math]::Round($duration, 2)) 秒" -ForegroundColor Cyan
        Write-Host "回答:" -ForegroundColor White
        Write-Host "$result" -ForegroundColor White
        Write-Host ""
        
        $successCount++
    }
    catch {
        Write-Host "`r✗ 请求失败" -ForegroundColor Red
        Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.ErrorDetails.Message) {
            Write-Host "详细错误: $($_.ErrorDetails.Message)" -ForegroundColor Red
        }
        Write-Host ""
        
        $failCount++
    }
}

# 测试结果汇总
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   测试结果汇总" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "总测试数: $($testCases.Count)" -ForegroundColor White
Write-Host "成功: $successCount" -ForegroundColor Green
Write-Host "失败: $failCount" -ForegroundColor $(if ($failCount -eq 0) { "Green" } else { "Red" })
Write-Host ""
Write-Host "测试完成！" -ForegroundColor Cyan

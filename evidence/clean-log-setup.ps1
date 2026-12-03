# Thiết lập PowerShell xuất log UTF-8 sạch, không lỗi font tiếng Việt và không dính mã màu ANSI
chcp 65001 > $null
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8
$PSDefaultParameterValues['Out-File:Encoding'] = 'utf8'
$env:NO_COLOR = '1'
Write-Host "Da bat UTF-8 (65001) va NO_COLOR=1 cho phien PowerShell hien tai."

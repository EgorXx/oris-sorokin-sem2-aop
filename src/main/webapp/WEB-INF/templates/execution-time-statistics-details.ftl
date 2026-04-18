<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Детальная статистика метода</title>
    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            padding: 32px;
            font-family: Arial, sans-serif;
            background: #f4f6f8;
            color: #1f2937;
        }

        .container {
            max-width: 1000px;
            margin: 0 auto;
        }

        .title {
            margin: 0 0 12px;
            font-size: 28px;
            font-weight: 700;
        }

        .method-name {
            margin: 0 0 24px;
            font-family: "JetBrains Mono", "Consolas", monospace;
            font-size: 15px;
            color: #374151;
            word-break: break-word;
        }

        .grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 16px;
        }

        .card {
            background: #ffffff;
            border-radius: 14px;
            padding: 20px;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
        }

        .label {
            font-size: 13px;
            color: #6b7280;
            margin-bottom: 8px;
        }

        .value {
            font-size: 24px;
            font-weight: 700;
            color: #111827;
        }

        .back-link {
            display: inline-block;
            margin-top: 24px;
            padding: 10px 14px;
            background: #111827;
            color: #ffffff;
            text-decoration: none;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 600;
        }

        .back-link:hover {
            background: #1f2937;
        }
    </style>
</head>
<body>
<div class="container">
    <h1 class="title">Детальная статистика</h1>
    <div class="method-name">${stat.methodName}</div>

    <div class="grid">
        <div class="card">
            <div class="label">Количество вызовов</div>
            <div class="value">${stat.count}</div>
        </div>

        <div class="card">
            <div class="label">Минимум</div>
            <div class="value">${stat.minMs?string["0.000"]} ms</div>
        </div>

        <div class="card">
            <div class="label">Максимум</div>
            <div class="value">${stat.maxMs?string["0.000"]} ms</div>
        </div>

        <div class="card">
            <div class="label">Среднее</div>
            <div class="value">${stat.avgMs?string["0.000"]} ms</div>
        </div>

        <div class="card">
            <div class="label">P50</div>
            <div class="value">${stat.p50Ms?string["0.000"]} ms</div>
        </div>

        <div class="card">
            <div class="label">P90</div>
            <div class="value">${stat.p90Ms?string["0.000"]} ms</div>
        </div>

        <div class="card">
            <div class="label">P95</div>
            <div class="value">${stat.p95Ms?string["0.000"]} ms</div>
        </div>

        <div class="card">
            <div class="label">P99</div>
            <div class="value">${stat.p99Ms?string["0.000"]} ms</div>
        </div>
    </div>

    <a class="back-link" href="/execution-time-statistics">Назад к списку</a>
</div>
</body>
</html>
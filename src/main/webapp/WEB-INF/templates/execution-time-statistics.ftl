<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Статистика времени выполнения методов</title>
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
            max-width: 1200px;
            margin: 0 auto;
        }

        .title {
            margin: 0 0 24px;
            font-size: 30px;
            font-weight: 700;
        }

        .card {
            background: #ffffff;
            border-radius: 14px;
            padding: 24px;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
        }

        table {
            width: 100%;
            border-collapse: collapse;
            overflow: hidden;
            border-radius: 12px;
        }

        thead {
            background: #111827;
            color: #ffffff;
        }

        th {
            text-align: left;
            padding: 14px 16px;
            font-size: 14px;
        }

        td {
            padding: 14px 16px;
            border-bottom: 1px solid #e5e7eb;
            font-size: 14px;
            vertical-align: middle;
        }

        tbody tr:hover {
            background: #f9fafb;
        }

        .method-name {
            font-family: "JetBrains Mono", "Consolas", monospace;
            font-size: 13px;
            word-break: break-word;
        }

        .badge {
            display: inline-block;
            min-width: 90px;
            padding: 6px 10px;
            border-radius: 999px;
            text-align: center;
            font-weight: 700;
            font-size: 13px;
        }

        .badge-count {
            background: #e0e7ff;
            color: #3730a3;
        }

        .badge-min {
            background: #dcfce7;
            color: #166534;
        }

        .badge-max {
            background: #fee2e2;
            color: #991b1b;
        }

        .badge-avg {
            background: #fef3c7;
            color: #92400e;
        }

        .details-link {
            display: inline-block;
            padding: 8px 12px;
            background: #111827;
            color: #ffffff;
            text-decoration: none;
            border-radius: 8px;
            font-size: 13px;
            font-weight: 600;
        }

        .details-link:hover {
            background: #1f2937;
        }

        .empty {
            padding: 18px;
            border-radius: 10px;
            background: #f9fafb;
            border: 1px solid #e5e7eb;
            color: #6b7280;
            font-size: 15px;
        }
    </style>
</head>
<body>
<div class="container">
    <h1 class="title">Статистика времени выполнения методов</h1>

    <div class="card">
        <#if statistics?has_content>
            <table>
                <thead>
                <tr>
                    <th>Метод</th>
                    <th>Количество вызовов</th>
                    <th>Минимум</th>
                    <th>Максимум</th>
                    <th>Среднее</th>
                    <th>Подробнее</th>
                </tr>
                </thead>
                <tbody>
                <#list statistics as stat>
                    <tr>
                        <td class="method-name">${stat.methodName}</td>
                        <td><span class="badge badge-count">${stat.count}</span></td>
                        <td><span class="badge badge-min">${stat.minMs?string["0.000"]} ms</span></td>
                        <td><span class="badge badge-max">${stat.maxMs?string["0.000"]} ms</span></td>
                        <td><span class="badge badge-avg">${stat.avgMs?string["0.000"]} ms</span></td>
                        <td>
                            <a class="details-link"
                               href="/execution-time-statistics/details?method=${stat.methodName?url}">
                                Открыть
                            </a>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        <#else>
            <div class="empty">
                Пока нет данных по времени выполнения методов.
            </div>
        </#if>
    </div>
</div>
</body>
</html>
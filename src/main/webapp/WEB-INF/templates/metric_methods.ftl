<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Статистика вызовов методов</title>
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
            max-width: 1100px;
            margin: 0 auto;
        }

        .title {
            margin: 0 0 24px;
            font-size: 30px;
            font-weight: 700;
        }

        .summary-card,
        .table-card {
            background: #ffffff;
            border-radius: 14px;
            padding: 24px;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
            margin-bottom: 24px;
        }

        .subtitle {
            margin: 0 0 18px;
            font-size: 18px;
            font-weight: 600;
            color: #4b5563;
        }

        .summary-value {
            font-size: 42px;
            font-weight: 700;
            color: #111827;
            margin-top: 8px;
        }

        .summary-label {
            font-size: 14px;
            color: #6b7280;
        }

        .empty {
            padding: 18px;
            border-radius: 10px;
            background: #f9fafb;
            border: 1px solid #e5e7eb;
            color: #6b7280;
            font-size: 15px;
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
            font-weight: 600;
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
            color: #111827;
            word-break: break-word;
        }

        .badge {
            display: inline-block;
            min-width: 70px;
            padding: 6px 12px;
            border-radius: 999px;
            text-align: center;
            font-weight: 700;
            font-size: 13px;
        }

        .badge-total {
            background: #e0e7ff;
            color: #3730a3;
        }

        .badge-success {
            background: #dcfce7;
            color: #166534;
        }

        .badge-failed {
            background: #fee2e2;
            color: #991b1b;
        }

        .footer-note {
            margin-top: 16px;
            font-size: 13px;
            color: #6b7280;
        }
    </style>
</head>
<body>
<div class="container">
    <h1 class="title">Статистика вызовов методов</h1>

    <div class="summary-card">
        <div class="summary-label">Общее количество вызовов всех методов</div>
        <div class="summary-value">${totalCount!0}</div>
    </div>

    <div class="table-card">
        <h2 class="subtitle">Метрики по методам</h2>

        <#if statistics?has_content>
            <table>
                <thead>
                <tr>
                    <th>Метод</th>
                    <th>Всего вызовов</th>
                    <th>Успешно</th>
                    <th>С ошибкой</th>
                </tr>
                </thead>
                <tbody>
                <#list statistics as methodName, stat>
                    <tr>
                        <td class="method-name">${methodName}</td>
                        <td>
                            <span class="badge badge-total">${stat.totalCount}</span>
                        </td>
                        <td>
                            <span class="badge badge-success">${stat.successCount}</span>
                        </td>
                        <td>
                            <span class="badge badge-failed">${stat.failedCount}</span>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        <#else>
            <div class="empty">
                Пока нет собранной статистики.
            </div>
        </#if>

        <div class="footer-note">
            Данные хранятся в памяти приложения и сбрасываются после перезапуска.
        </div>
    </div>
</div>
</body>
</html>
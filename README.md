# resource-booking

מערכת SaaS לניהול הזמנות, משאבים ותורים עבור ארגונים.

זה פרויקט לימודי: המטרה היא להבין כל שכבה, ולכתוב חלק מהקוד בעצמך.

## מה בונים

- כמה ארגונים באותה מערכת (Multi-Tenant)
- חדרים, ציוד, מתקנים ומשאבים
- הזמנות בזמן אמת בלי כפילויות
- משתמשים, מנהלים והרשאות
- רשימות המתנה והקצאה אוטומטית
- התראות ותזכורות
- דוחות
- Audit Logs

## סטאק

- Backend: Java 21, Spring Boot, Spring Security, Hibernate
- Database: PostgreSQL, Redis, Flyway
- Messaging: Apache Kafka
- Frontend: React, TypeScript
- Infra: Docker, AWS, GitHub Actions, GitLab CI
- Testing: JUnit, Mockito, Testcontainers, k6
- Monitoring: Prometheus, Grafana

## איך עובדים כאן

1. קודם מבינים את הרעיון של השלב.
2. אחר כך אתה כותב גרסה ראשונה.
3. אחר כך עוברים על הקוד, מתקנים, ומסבירים למה.

אל תקפוץ ל-Kafka, Redis או AWS לפני שיש הזמנה אחת שעובדת מקצה לקצה.

## מצב נוכחי

יש API מלא למשאבים בזיכרון: יצירה, רשימה, חיפוש לפי id, עדכון ומחיקה. יש ולידציה וטסטים. עדיין בלי מסד נתונים, ארגונים, או הזמנות.

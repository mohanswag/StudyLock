
package com.example.simplenotes;

import java.util.Locale;

public class TutorKnowledge {

    public static final String[] JAVA_TOPICS = {
            "Constructor",
            "Method Overriding",
            "Polymorphism",
            "Exception Handling"
    };

    public static final String[] SQL_TOPICS = {
            "WHERE vs HAVING",
            "Primary Key",
            "SQL Joins",
            "Subquery"
    };

    public static final String[] PYTHON_TOPICS = {
            "List vs Tuple",
            "Python Functions",
            "Python Decorators",
            "Exception Handling"
    };

    public static String[] topics(String subject) {
        if (subject.equals("SQL")) {
            return SQL_TOPICS;
        }

        if (subject.equals("Python")) {
            return PYTHON_TOPICS;
        }

        return JAVA_TOPICS;
    }

    public static String find(
            String subject,
            String question
    ) {

        String q = question.toLowerCase(Locale.ROOT);

        if (subject.equals("Java")) {

            if (q.contains("constructor")) {
                return "JAVA CONSTRUCTORS\n\n" +
                        "DEFINITION\n" +
                        "A constructor is a special class member " +
                        "used to initialize a newly created object.\n\n" +
                        "TECHNICAL RULES\n" +
                        "1. Its name matches the class name.\n" +
                        "2. It has no declared return type.\n" +
                        "3. It can be overloaded.\n" +
                        "4. It cannot be overridden or inherited.\n" +
                        "5. It cannot be static, abstract, or final.\n" +
                        "6. If a class declares no constructor, " +
                        "the compiler supplies a default constructor.\n\n" +
                        "EXAMPLE\n" +
                        "class Student {\n" +
                        "    String name;\n\n" +
                        "    Student(String name) {\n" +
                        "        this.name = name;\n" +
                        "    }\n" +
                        "}\n\n" +
                        "INTERVIEW POINT\n" +
                        "Constructors initialize instances; " +
                        "they are not ordinary methods.";
            }

            if (q.contains("overrid")) {
                return "METHOD OVERRIDING IN JAVA\n\n" +
                        "DEFINITION\n" +
                        "A subclass supplies an implementation " +
                        "of an inherited instance method using " +
                        "an override-compatible signature.\n\n" +
                        "IMPORTANT RULES\n" +
                        "1. Supports runtime polymorphism.\n" +
                        "2. Static methods are hidden, not overridden.\n" +
                        "3. Final methods cannot be overridden.\n" +
                        "4. A private method is not overridden.\n" +
                        "5. The overriding method cannot reduce visibility.\n" +
                        "6. Covariant reference return types are supported.\n\n" +
                        "EXAMPLE\n" +
                        "class Animal {\n" +
                        "    void sound() {\n" +
                        "        System.out.println(\"Animal\");\n" +
                        "    }\n" +
                        "}\n\n" +
                        "class Dog extends Animal {\n" +
                        "    @Override\n" +
                        "    void sound() {\n" +
                        "        System.out.println(\"Bark\");\n" +
                        "    }\n" +
                        "}\n\n" +
                        "INTERVIEW POINT\n" +
                        "The implementation invoked for an " +
                        "overridden instance method depends " +
                        "on the actual runtime object.";
            }

            if (q.contains("polymorphism")) {
                return "POLYMORPHISM IN JAVA\n\n" +
                        "Polymorphism means one interface or " +
                        "operation can exhibit different behavior.\n\n" +
                        "METHOD OVERLOADING\n" +
                        "Different parameter lists are resolved " +
                        "by the compiler.\n\n" +
                        "METHOD OVERRIDING\n" +
                        "An overridden instance method is " +
                        "dispatched using the runtime object type.\n\n" +
                        "EXAMPLE\n" +
                        "Animal a = new Dog();\n" +
                        "a.sound(); // Calls Dog.sound()\n\n" +
                        "BENEFITS\n" +
                        "Extensibility, reusable APIs, and " +
                        "loose coupling through interfaces.\n\n" +
                        "IMPORTANT\n" +
                        "Fields and static methods do not use " +
                        "runtime overriding dispatch.";
            }

            if (q.contains("exception")) {
                return "EXCEPTION HANDLING IN JAVA\n\n" +
                        "Exception handling provides a mechanism " +
                        "for responding to abnormal conditions " +
                        "during program execution.\n\n" +
                        "KEYWORDS\n" +
                        "try, catch, finally, throw, throws.\n\n" +
                        "CHECKED EXCEPTIONS\n" +
                        "Must generally be caught or declared.\n\n" +
                        "UNCHECKED EXCEPTIONS\n" +
                        "RuntimeException and subclasses do not " +
                        "require catch-or-declare handling.\n\n" +
                        "EXAMPLE\n" +
                        "try {\n" +
                        "    int x = 10 / 0;\n" +
                        "} catch (ArithmeticException e) {\n" +
                        "    System.out.println(\"Invalid division\");\n" +
                        "}\n\n" +
                        "BEST PRACTICE\n" +
                        "Catch specific exception types and " +
                        "avoid silently swallowing failures.";
            }
        }

        if (subject.equals("SQL")) {

            if (q.contains("where") && q.contains("having")) {
                return "WHERE VS HAVING — ORACLE SQL\n\n" +
                        "WHERE filters individual rows before " +
                        "aggregation and grouping.\n\n" +
                        "HAVING filters groups based on group " +
                        "conditions, commonly aggregate results.\n\n" +
                        "EXAMPLE\n" +
                        "SELECT deptno, COUNT(*)\n" +
                        "FROM emp\n" +
                        "WHERE sal > 1000\n" +
                        "GROUP BY deptno\n" +
                        "HAVING COUNT(*) > 2;\n\n" +
                        "EXECUTION CONCEPT\n" +
                        "FROM -> WHERE -> GROUP BY -> HAVING " +
                        "-> SELECT -> ORDER BY (conceptual order).\n\n" +
                        "INTERVIEW POINT\n" +
                        "COUNT(*) > 2 cannot be used directly " +
                        "as an aggregate condition in WHERE.";
            }

            if (q.contains("primary key")) {
                return "PRIMARY KEY — ORACLE SQL\n\n" +
                        "A primary key is a constraint that " +
                        "uniquely identifies each table row.\n\n" +
                        "RULES\n" +
                        "1. It prohibits duplicate key values.\n" +
                        "2. Primary key columns cannot be NULL.\n" +
                        "3. A table can have one primary key constraint.\n" +
                        "4. It may contain multiple columns.\n\n" +
                        "EXAMPLE\n" +
                        "CREATE TABLE student (\n" +
                        "    id NUMBER PRIMARY KEY,\n" +
                        "    name VARCHAR2(50)\n" +
                        ");\n\n" +
                        "COMPARISON\n" +
                        "A UNIQUE constraint is distinct from " +
                        "a PRIMARY KEY and has different NULL rules.";
            }

            if (q.contains("join")) {
                return "JOINS — ORACLE SQL\n\n" +
                        "A JOIN combines rows from tables " +
                        "according to a join condition.\n\n" +
                        "INNER JOIN: Only matching pairs.\n" +
                        "LEFT JOIN: All left rows plus matches.\n" +
                        "RIGHT JOIN: All right rows plus matches.\n" +
                        "FULL OUTER JOIN: Matched and unmatched " +
                        "rows from both sides.\n" +
                        "SELF JOIN: Joins a table to itself.\n\n" +
                        "EXAMPLE\n" +
                        "SELECT e.ename, d.dname\n" +
                        "FROM emp e\n" +
                        "INNER JOIN dept d\n" +
                        "ON e.deptno = d.deptno;\n\n" +
                        "INTERVIEW POINT\n" +
                        "Missing or incorrect join conditions " +
                        "may produce unexpected row counts.";
            }

            if (q.contains("subquery")) {
                return "SUBQUERY — ORACLE SQL\n\n" +
                        "A subquery is a query nested within " +
                        "another SQL statement.\n\n" +
                        "EXAMPLE\n" +
                        "SELECT ename, sal\n" +
                        "FROM emp\n" +
                        "WHERE sal > (\n" +
                        "    SELECT AVG(sal) FROM emp\n" +
                        ");\n\n" +
                        "TYPES\n" +
                        "Single-row, multi-row, correlated, " +
                        "scalar, and nested subqueries.\n\n" +
                        "IMPORTANT\n" +
                        "Use IN, ANY, ALL, or EXISTS as appropriate. " +
                        "A scalar subquery must return at most one row.";
            }
        }

        if (subject.equals("Python")) {

            if (q.contains("list") && q.contains("tuple")) {
                return "LIST VS TUPLE — PYTHON\n\n" +
                        "LIST\n" +
                        "An ordered, mutable sequence. " +
                        "Typically created using [].\n\n" +
                        "TUPLE\n" +
                        "An ordered, immutable sequence. " +
                        "Often written using ().\n\n" +
                        "EXAMPLE\n" +
                        "items = [1, 2, 3]\n" +
                        "items.append(4)\n\n" +
                        "values = (1, 2, 3)\n\n" +
                        "IMPORTANT\n" +
                        "Tuples cannot have their elements " +
                        "reassigned, although mutable objects " +
                        "inside tuples can still change.\n\n" +
                        "INTERVIEW POINT\n" +
                        "Choose lists for editable collections " +
                        "and tuples for fixed sequences.";
            }

            if (q.contains("function")) {
                return "FUNCTIONS IN PYTHON\n\n" +
                        "A function is a reusable callable " +
                        "defined using def or other callable mechanisms.\n\n" +
                        "EXAMPLE\n" +
                        "def add(a, b):\n" +
                        "    return a + b\n\n" +
                        "print(add(10, 20))  # 30\n\n" +
                        "KEY CONCEPTS\n" +
                        "Parameters, arguments, return values, " +
                        "default arguments, *args and **kwargs, " +
                        "scope, closures, and first-class functions.\n\n" +
                        "IMPORTANT\n" +
                        "A function without an explicit return " +
                        "statement returns None.";
            }

            if (q.contains("decorator")) {
                return "DECORATORS IN PYTHON\n\n" +
                        "A decorator is a callable that takes " +
                        "another callable or class and returns " +
                        "a modified or wrapped object.\n\n" +
                        "EXAMPLE\n" +
                        "from functools import wraps\n\n" +
                        "def log_call(func):\n" +
                        "    @wraps(func)\n" +
                        "    def wrapper(*args, **kwargs):\n" +
                        "        print('Calling function')\n" +
                        "        return func(*args, **kwargs)\n" +
                        "    return wrapper\n\n" +
                        "@log_call\n" +
                        "def greet():\n" +
                        "    print('Hello')\n\n" +
                        "greet()\n\n" +
                        "USES\n" +
                        "Logging, validation, caching, " +
                        "authentication and instrumentation.";
            }

            if (q.contains("exception")) {
                return "EXCEPTION HANDLING IN PYTHON\n\n" +
                        "Python uses exceptions to signal " +
                        "errors and exceptional conditions.\n\n" +
                        "EXAMPLE\n" +
                        "try:\n" +
                        "    value = 10 / 0\n" +
                        "except ZeroDivisionError:\n" +
                        "    print('Cannot divide by zero')\n" +
                        "finally:\n" +
                        "    print('Completed')\n\n" +
                        "OTHER KEYWORDS\n" +
                        "raise and else.\n\n" +
                        "BEST PRACTICE\n" +
                        "Catch specific exceptions and avoid " +
                        "unnecessarily broad except clauses.";
            }
        }

        return null;
    }

    public static String byTopic(
            String subject,
            String topic
    ) {
        return find(subject, topic);
    }
}

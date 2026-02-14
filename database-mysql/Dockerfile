FROM mysql:8.0

ENV MYSQL_ROOT_PASSWORD=prs_root_2024
ENV MYSQL_DATABASE=prs_db
ENV LANG=C.UTF-8

COPY init.sql /docker-entrypoint-initdb.d/

EXPOSE 3306

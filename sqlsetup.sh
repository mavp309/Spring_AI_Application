#!/usr/bin/env bash
set -e

DB_PASS="rootpass"
SQL_FILE="shopdb.sql"

echo "=== 1. Checking MySQL installation ==="
if ! command -v mysqld >/dev/null 2>&1; then
    echo "MySQL not found. Installing Oracle MySQL 8.4..."
    
    # Pre-select MySQL 8.4 LTS so the purple menu doesn't block the script
    echo "mysql-apt-config mysql-apt-config/select-server select mysql-8.4-lts" | sudo debconf-set-selections
    echo "mysql-apt-config mysql-apt-config/select-tools select Enabled" | sudo debconf-set-selections

    curl -fLO https://dev.mysql.com/get/mysql-apt-config_0.8.40-1_all.deb
    sudo DEBIAN_FRONTEND=noninteractive dpkg -i mysql-apt-config_0.8.40-1_all.deb
    rm -f mysql-apt-config_0.8.40-1_all.deb

    sudo apt-get update
    sudo DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server
else
    echo "MySQL is already installed."
fi

echo "=== 2. Starting MySQL server ==="
if ! pgrep -x mysqld >/dev/null 2>&1; then
    sudo mkdir -p /var/run/mysqld
    sudo chown mysql:mysql /var/run/mysqld
    sudo mysqld --user=mysql --daemonize --socket=/var/run/mysqld/mysqld.sock

    # Wait until MySQL is ready to accept connections
    for i in {1..15}; do
        if sudo mysqladmin ping --silent >/dev/null 2>&1 || mysqladmin -u root -p"$DB_PASS" ping --silent >/dev/null 2>&1; then
            break
        fi
        sleep 1
    done
    echo "MySQL started."
else
    echo "MySQL is already running."
fi

echo "=== 3. Configuring root password ==="
if ! mysql -u root -p"$DB_PASS" -e "SELECT 1;" >/dev/null 2>&1; then
    sudo mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY '${DB_PASS}'; FLUSH PRIVILEGES;"
    echo "Root password configured."
else
    echo "Root password already configured."
fi

echo "=== 4. Importing ${SQL_FILE} ==="
if [ -f "$SQL_FILE" ]; then
    mysql -u root -p"$DB_PASS" < "$SQL_FILE"
    echo "Imported ${SQL_FILE} successfully."
    mysql -u root -p"$DB_PASS" shopdb -e "SHOW TABLES;"
else
    echo "Warning: ${SQL_FILE} not found in $(pwd). Skipping import."
fi

echo "=== Done! Run your Spring Boot app with: ==="
echo "export DB_USER=\"root\""
echo "export DB_PASSWORD=\"${DB_PASS}\""
echo "./mvnw spring-boot:run"

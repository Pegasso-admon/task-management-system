#!/bin/bash

# Base URL
BASE_URL="http://localhost:8080/api"

extract_json_field() {
    echo $1 | sed -n "s/.*\"$2\":\"\([^\"]*\)\".*/\1/p"
}

echo "Waiting for application to start..."
for i in {1..30}; do
    if curl -s -f "$BASE_URL/../actuator/health" > /dev/null; then
        echo "Application started!"
        break
    fi
    echo "Waiting for app... ($i)"
    sleep 2
done

# 1. Register
echo "1. Registering new user..."
REGISTER_RESPONSE=$(curl -s -X POST $BASE_URL/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"apitest3","email":"apitest3@example.com","password":"password123"}')
echo "Register Response: $REGISTER_RESPONSE"

# Try to get Token and UserID from register response
TOKEN=$(extract_json_field "$REGISTER_RESPONSE" "token")
USER_ID=$(extract_json_field "$REGISTER_RESPONSE" "userId")

# 2. If Token missing, try Login
if [ -z "$TOKEN" ]; then
    echo -e "\n2. Logging in (Register failed or user exists)..."
    LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/login \
      -H "Content-Type: application/json" \
      -d '{"username":"apitest3","password":"password123"}')
    echo "Login Response: $LOGIN_RESPONSE"
    TOKEN=$(extract_json_field "$LOGIN_RESPONSE" "token")
    USER_ID=$(extract_json_field "$LOGIN_RESPONSE" "userId")
fi

echo "Token: $TOKEN"
echo "User ID: $USER_ID"

if [ -z "$TOKEN" ]; then
    echo "Login/Register failed. Token missing."
    exit 1
fi

if [ -z "$USER_ID" ]; then
    echo "User ID missing from response. Cannot proceed with Project Creation."
    exit 1
fi

AUTH_HEADER="Authorization: Bearer $TOKEN"

echo -e "\n3. Creating a Project..."
PROJECT_RESP=$(curl -s -X POST $BASE_URL/projects \
  -H "Content-Type: application/json" \
  -H "$AUTH_HEADER" \
  -d "{\"name\":\"Test Project 3\",\"description\":\"Testing API APIs\",\"ownerId\":\"$USER_ID\",\"startDate\":\"2026-01-01T00:00:00\",\"endDate\":\"2026-12-31T23:59:59\"}")
echo "Create Project Response: $PROJECT_RESP"
PROJECT_ID=$(extract_json_field "$PROJECT_RESP" "id")

if [ -z "$PROJECT_ID" ]; then
    echo "Project creation failed."
    exit 1
fi

echo -e "\n4. Listing Projects..."
curl -s -X GET $BASE_URL/projects -H "$AUTH_HEADER" | head -c 200
echo "..."

echo -e "\n5. Creating a Task..."
TASK_RESP=$(curl -s -X POST $BASE_URL/tasks \
  -H "Content-Type: application/json" \
  -H "$AUTH_HEADER" \
  -d "{\"title\":\"Test Task\",\"description\":\"Do unit tests\",\"projectId\":\"$PROJECT_ID\",\"dueDate\":\"2026-12-31T23:59:59\",\"assignedTo\":\"$USER_ID\"}")
echo "Create Task Response: $TASK_RESP"
TASK_ID=$(extract_json_field "$TASK_RESP" "id")

if [ -z "$TASK_ID" ]; then
    echo "Task creation failed."
    exit 1
fi

echo -e "\n6. Update Task..."
curl -s -X PUT $BASE_URL/tasks/$TASK_ID \
  -H "Content-Type: application/json" \
  -H "$AUTH_HEADER" \
  -d "{\"title\":\"Updated Task Title\",\"description\":\"Updated Desc\",\"status\":\"IN_PROGRESS\",\"priority\":\"HIGH\",\"dueDate\":\"2026-12-31T23:59:59\",\"assignedTo\":\"$USER_ID\",\"projectId\":\"$PROJECT_ID\"}"

echo -e "\n7. Get Tasks (Paginated custom)..."
# Using page 0, size 5
RESPONSE=$(curl -s -X GET "$BASE_URL/tasks?page=0&size=5" -H "$AUTH_HEADER")
echo $RESPONSE | head -c 300
echo "..."

# Verify pagination key 'content' exists
if [[ "$RESPONSE" != *"content"* ]]; then
    echo "Pagination verification FAILED: 'content' field missing."
    exit 1
fi

echo -e "\n8. Complete Task..."
curl -s -X POST $BASE_URL/tasks/$TASK_ID/complete -H "$AUTH_HEADER"

echo -e "\n9. Delete Task..."
curl -s -X DELETE $BASE_URL/tasks/$TASK_ID -H "$AUTH_HEADER" -v 2>&1 | grep "HTTP"

echo -e "\n10. Delete Project..."
curl -s -X DELETE $BASE_URL/projects/$PROJECT_ID -H "$AUTH_HEADER" -v 2>&1 | grep "HTTP"

echo -e "\nDone. Verification Successful."

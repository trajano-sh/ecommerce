trap "kill 0" EXIT

cd backend
mvn spring-boot:run &
cd ..
cd frontend
npm run dev

wait
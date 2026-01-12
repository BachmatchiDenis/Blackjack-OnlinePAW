# Blackjack Web

Aplicație full-stack pentru blackjack multiplayer în timp real, construită cu React + Vite pe front-end și Spring Boot + WebSockets pe back-end. Obiectivele principale sunt respectarea regulilor standard de blackjack, suport pentru acțiuni Hit/Stand/Double, lobby cu liste de mese și sincronizare instantanee prin STOMP.

## Structură
- `client/` – aplicație React TypeScript cu Axios pentru REST și `@stomp/stompjs` pentru WebSocket.
- `server/` – Spring Boot 3 cu module REST + STOMP, JPA pentru MySQL și servicii care gestionează starea meselor.

## Pași pentru rulare

### Backend
```powershell
cd server
mvn spring-boot:run
```

Implicit aplicația pornește pe o bază **H2 in-memory**, astfel încât să poată rula fără infrastructură suplimentară. Pentru MySQL creați `application-mysql.properties` (deja inclus) și porniți cu `SPRING_PROFILES_ACTIVE=mysql` pentru a folosi baza reală.

### Frontend
```powershell
cd client
npm install
npm run dev
```

Clientul pornește implicit pe `http://localhost:5173` și proxiază cererile `/api` respectiv `/ws` către serverul Spring Boot de pe `http://localhost:8080`.

## Flux
1. Utilizatorul se autentifică (înregistrare automată dacă nu există).
2. Din lobby creează sau alege o masă, iar serverul trimite starea curentă.
3. Pariurile și acțiunile Hit/Stand/Double se trimit prin STOMP la `/app/table.*`, iar rezultatele se distribuie tuturor clienților subscriși la `/topic/table.{id}`.
4. Dealer-ul automat joacă după reguli clasice (Hit sub 17, Stand la 17+) și serverul settlează jetoanele.

## Teste rapide
- Backend: `mvn test` în folderul `server`.
- Frontend: `npm run build` în folderul `client` pentru a verifica tipurile și bundle-ul.


# Programozás 5 – 2. zárthelyi

A megoldás terve Spring Data JPA backendet és Angular felületet használ. A workspace-ben az Angular projekt mappája `zh-angular`, ezért az útmutató ezt az útvonalat használja. A Java-források a `zh-backend/src/main/java/hu/mik/pte/prog5/zh/` alatt vannak.

## 1. PostgreSQL és Docker Compose

- A `zh-backend/develop/docker-compose.yml` már tartalmazza az `IU8FD2` Neptun-kódot a projektnévben, a `course_manager` felhasználót, a `Secret12345678.` jelszót és az `"5435:5432"` portleképezést. A bal oldal a gépről elérhető port, a jobb oldal a konténer portja. Ha másik külső port kell, a leképezés mellé kerüljön az elvárt `# 5435:5432` komment.
- A PostgreSQL 18 kötetét a `/var/lib/postgresql` útvonalon kell csatolni. Az `init-db.sql` maradjon a `/docker-entrypoint-initdb.d/` alatt. A szkript az első inicializáláskor hozza létre a `course_db` adatbázist, a táblákat és a mintaadatokat. A Compose-ban szereplő `POSTGRES_DB: pgdata` az inicializálás kiinduló adatbázisa.
- A `zh-backend/src/main/resources/application.yaml` még az 5432-es külső portot és a pont nélküli jelszót használja. A JDBC URL legyen `jdbc:postgresql://localhost:5435/course_db`, a jelszó pedig `Secret12345678.`. A backend HTTP-portja 8082.
- Ha a kötetet korábban más jelszóval inicializáltad, a Compose környezeti változó átírása önmagában nem módosítja a meglévő adatbázis-felhasználó jelszavát.

A gyökérmappából így indítható és ellenőrizhető az adatbázis:

```powershell
docker compose -f .\zh-backend\develop\docker-compose.yml up -d
docker compose -f .\zh-backend\develop\docker-compose.yml exec postgres pg_isready -U course_manager -d course_db
```

## 2. Entitások és repository-k

- A `pom.xml` már tartalmazza a Spring Data JPA-t. A `Course` és a `Student` osztályban már szerepel az `@Entity`, az `@Id` és az `IDENTITY` generálás, amely illik a PostgreSQL `SERIAL` oszlopaihoz. Adj hozzáférő metódusokat a mapper és a service által használt mezőkhöz. Ha Lombokot választasz, vedd fel a függőséget, és támaszkodj a célzott getter és setter annotációkra.
- A meglévő `CourseRepository extends JpaRepository<Course, Long>` és `StudentRepository extends JpaRepository<Student, Long>` típusparaméterei jók. A `CourseRepository` saját `listAll()`, `listById()`, `save()` és `deleteById()` deklarációit vedd ki. A használható örökölt műveletek a `findAll()`, `findById(id)`, `save(entity)` és hallgatónál a `deleteById(id)`.
- A kurzus repository saját lekérdezése legyen `List<Course> findAllByArchivedFalse();`. A Spring Data a névből állítja elő a szűrést. A kurzus törlését a service intézze az archiválási jelző átállításával.

## 3. Service-ek és DTO-mapping

A `CourseService` és a `StudentService` legyen Spring bean. Használj konstruktoros injektálást a repository interfészekhez és a mapperhez. Ha a service-ekhez interfészt vezetsz be, a controller azt kapja meg.

- A `pom.xml`-be vedd fel például a ModelMapper függőségét, és regisztrálj egy `ModelMapper` beant. A DTO-k és entitások közötti átalakítást a mapper végezze. ModelMapperhez a célosztályoknak legyen elérhető paraméter nélküli konstruktoruk és írható tulajdonságaik.
- A `SaveCourseDTO` és a `SaveStudentDTO` jelenleg tartalmaz `id` mezőt. Az írási mappingben hagyd ki az azonosítót, vagy vedd ki a mezőt az írási DTO-kból. Létrehozáskor az adatbázis generálja az azonosítót, módosításkor az útvonalban kapott ID jelöli ki a rekordot.
- A `listAllCourses()` az aktív kurzusokat kérje le a `findAllByArchivedFalse()` metódussal, és alakítsa őket `CourseDTO`-vá. A `listAllStudents()` a `findAll()` eredményéből adjon `StudentDTO` listát. A `loadCourse(id)` és a `loadStudent(id)` használja a `findById()`-t, és hiányzó rekordnál dobjon az API-ban 404-re fordított kivételt.
- A `createCourse(SaveCourseDTO)` és a `createStudent(SaveStudentDTO)` képezze le a DTO-t új entitásra, mentse, majd a mentett példányból képezze a válasz DTO-t. A `Course.archived` alapértéke legyen `false`, mert az oszlop `NOT NULL`.
- Az `updateCourse(id, dto)` és az `updateStudent(id, dto)` előbb töltse be az entitást, és hiány esetén dobjon kivételt. A mapper a betöltött példányra vigye át a szerkeszthető mezőket. A meglévő azonosító, archiválási állapot és kapcsolatok így megőrizhetők.
- A `deleteCourse(id)` ellenőrizze a létezést, állítsa az `archived` értékét `true`-ra, és mentse a kurzust. A `deleteStudent(id)` a létezés ellenőrzése után előbb szüntesse meg a hozzárendeléseket, majd törölje a hallgatót egy tranzakcióban. A kapcsolótábla idegen kulcsa miatt a sorrend számít.

## 4. REST controllerek

A `CourseController` és a `StudentController` kapjon `@RestController`-t és osztályszintű `@RequestMapping`-et. A metódusok az URL-azonosítót `@PathVariable`-lal, a kérés törzsét `@RequestBody`-val vegyék át, és delegáljanak a service-nek.

| HTTP | Kurzus | Hallgató |
|---|---|---|
| GET | `/api/courses` – `listAllCourses` | `/api/students` – `listAllStudents` |
| GET | `/api/courses/{id}` – `loadCourse` | `/api/students/{id}` – `loadStudent` |
| POST | `/api/courses` – `createCourse` | `/api/students` – `createStudent` |
| PUT | `/api/courses/{id}` – `editCourse` | `/api/students/{id}` – `editStudent` |
| DELETE | `/api/courses/{id}` – `deleteCourse` | `/api/students/{id}` – `deleteStudent` |

A kiírás a hallgató controller írási metódusainál `StudentDTO`-t, a service-ben `SaveStudentDTO`-t kér. Tartsd meg mindkét szignatúrát, és a beérkező `StudentDTO`-t a mapperrel alakítsd át `SaveStudentDTO`-vá. A létrehozásra adhatsz 201-es, a törlésre 204-es HTTP-választ. A kurzus controllerben már szerepel az Angular fejlesztői címéhez tartozó CORS-beállítás.

## 5. Kurzusok és hallgatók kapcsolata

A `Course` legyen a JPA-kapcsolat tulajdonosa. A hallgatók halmazát `@ManyToMany` annotációval és `@JoinTable(name = "course_student", joinColumns = @JoinColumn(name = "course_id"), inverseJoinColumns = @JoinColumn(name = "student_id"))` beállítással kösd a meglévő kapcsolótáblához. Inicializáld a halmazt üresen. A kapcsolatból mellőzd a törlési kaszkádot, mert a hallgatók önálló entitások.

| HTTP | Útvonal | CourseService |
|---|---|---|
| GET | `/api/courses/{courseId}/students` | `listEnrolledStudents(courseId)` |
| PUT | `/api/courses/{courseId}/students/{studentId}` | `enrollStudent(studentId, courseId)` |
| DELETE | `/api/courses/{courseId}/students/{studentId}` | `dropStudent(studentId, courseId)` |

A listázás a kurzus hallgatóit tranzakción belül képezze `StudentDTO`-kká, mert a kapcsolat betöltése késleltetett lehet. Felvétel és levétel előtt mindkét rekordot keresd meg. A tranzakción belül módosítsd a kurzushoz tartozó halmazt. Az ismételt PUT ugyanazt a hozzárendelést eredményezze. Hallgató törlésénél a hozzá tartozó kurzusokat egy kapcsolatra szűrő repository-lekérdezéssel kérheted le, majd a tulajdonos oldali halmazokból távolítsd el a hallgatót.

## 6. OpenAPI és validáció

- A Springdoc függőség már megvan. Mindkét controllerhez adj `@Tag` leírást, és minden végponthoz rövid `@Operation(summary = "...")` összefoglalót, a három hozzárendelési végponttal együtt.
- Add hozzá a `spring-boot-starter-validation` függőséget. A beérkező DTO-k név mezőin legyen `@NotBlank`, a hallgatói e-mail mezőn pedig `@NotBlank` és `@Email`. A hallgató controller a `StudentDTO`-t kapja, ezért azon is legyenek a korlátozások.
- A POST és PUT kérések törzsénél használj `@Valid @RequestBody`-t. Ellenőrizd a `http://localhost:8082/swagger-ui/index.html` oldalon, hogy az üres név és a hibás e-mail 400-at, a hiányzó rekord módosítása és törlése 404-et ad.

## 7. Angular kurzuslista

| Fájl a `zh-angular/src/app/` alatt | Változtatás |
|---|---|
| `app.config.ts` | Vedd fel a `provideHttpClient()` providert, hogy a `CourseService` megkapja a `HttpClient`-et. |
| `app.routes.ts` | Rendeld a `courses` útvonalhoz a `CourseListComponent`-et, és irányítsd át az üres útvonalat ide `pathMatch: 'full'` beállítással. |
| `app.html` | Tedd az `<app-header />` elemet a router outlet fölé. A gyökérkomponens már importálja a headert. |
| `components/header/header.ts`, `header.html` | Cseréld a helyőrzőt `IU8FD2`-re, jelenítsd meg a címet, és adj hozzá `routerLink="/courses"` hivatkozást. |
| `components/course-list/course-list.component.ts` | Az `ngOnInit()` hívja a `CourseService.listCourses()` metódust, és tárolja el a választ a sablonhoz. |
| `components/course-list/course-list.component.html` | Jeleníts meg táblázatot `ID` és `Név` oszloppal. Angular `@for` esetén használj `track course.id` követést. |
| `core/services/course.service.ts`, `core/model/course.model.ts` | A meglévő `http://localhost:8082/api/courses` URL egyezik a backenddel. A lista DTO alakját igazítsd a Java `CourseDTO`-hoz, amely jelenleg `id` és `name` mezőt tartalmaz. |

A backend futása mellett a `zh-angular` mappában futtasd az `npm ci`, majd az `npm start` parancsot. A `http://localhost:4200/courses` oldalon ellenőrizd a header linkjét, a Neptun-kódot és a backendről érkező sorokat. Archiválj egy kurzust a backenden, és frissítés után ellenőrizd, hogy kikerült a listából. Az `npm run build` az Angular sablonokat is ellenőrzi.

## 8. Bónusz – kétlépcsős Dockerfile

A `zh-backend/Dockerfile` első szakasza Maven és JDK 21 környezetben, a forrásból futtassa a `mvn -B clean package -DskipTests` parancsot. A konténeres buildben azért maradhatnak ki a tesztek, mert a mellékelt Spring kontextusteszt PostgreSQL-kapcsolatot igényelhet. A beadás előtt külön futtasd le a teljes Maven buildet.

A második szakasz egy Java 21 futtatókörnyezet legyen. `COPY --from=build` segítségével emeld át a `target/zh-0.0.1-SNAPSHOT.jar` fájlt `app.jar` néven, és indítsd `ENTRYPOINT ["java", "-jar", "app.jar"]` paranccsal. Az alkalmazás 8082-es porton fut. Konténerben a JDBC URL-t `SPRING_DATASOURCE_URL` környezeti változóval állítsd a tényleges adatbázis-címre. Ha a backend a Compose-hálózaton fut, az URL `jdbc:postgresql://postgres:5432/course_db`.

A workspace gyökeréből ellenőrizd, hogy a Dockerfile forrásból épít:

```powershell
docker build -t zh-backend-iu8fd2 .\zh-backend
```

## Ellenőrzés és beadás

1. Indítsd el a PostgreSQL-t, majd a `zh-backend` mappában futtasd a `mvn clean package` parancsot. A Windowsos wrapper megfelelője `.\mvnw.cmd clean package`. A kiírás szerinti buildet tesztkihagyás nélkül ellenőrizd.
2. Indítsd el a backendet a `zh-backend` mappából a `java -jar target/zh-0.0.1-SNAPSHOT.jar` paranccsal. Hozz létre egy kurzust és egy hallgatót, rendeld hozzá a hallgatót, kérdezd le és szüntesd meg a kapcsolatot, majd ellenőrizd a módosítást és a törlést. A kurzus archiválása után az adatbázisban maradjon meg a rekord `archived=true` értékkel.
3. Távolítsd el a `zh-backend/target` mappát. A `zh2-IU8FD2.zip` fájlba a `zh-backend` és a `zh-angular` projekt kerüljön. Hagyd ki az Angular `node_modules`, `.angular` és `dist` mappáját, és ellenőrizd a ZIP tartalmát feltöltés előtt.

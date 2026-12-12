# Programozás 5 – ZH2 gyakorlás üres mappából

A [régi feladatsor](zh2.pdf) témáját használjuk az új szabályokkal. Mindkét projektet te generálod. A mappert kézzel írod, Lombok, ModelMapper és MapStruct nélkül. A portok, nevek és a beadási forma a régi feladatból származnak. Az új kiírás alapján cseréld őket.

## 0. Projektgenerálás

Nyiss egy üres gyakorlómappát a mintaprojekten kívül. Ellenőrizd a környezetet a `java -version`, `mvn -v`, `node -v`, `npm -v` és `docker compose version` parancsokkal. A Maven is JDK 21-et használjon.

### Backend a [Spring Initializr](https://start.spring.io/) segítségével

| Beállítás | A mintához illő érték |
|---|---|
| Project, Language, Packaging | Maven, Java, Jar |
| Java, Spring Boot | 21, a mintában 3.5.8. Ha elérhető, válassz stabil 3.5.x verziót |
| Group, Artifact, Name | `hu.mik.pte.prog5`, `zh`, `zh` |
| Package name | `hu.mik.pte.prog5.zh` |
| Dependencies | Spring Web, Spring Data JPA, PostgreSQL Driver, Validation |
| Configuration | YAML. Ha properties fájlt kaptál, nevezd át `application.yaml`-ra és használj YAML-szintaxist |

Generate után bontsd ki úgy, hogy a `zh-backend/pom.xml` közvetlenül elérhető legyen. Az OpenAPI-feladathoz a minta Boot 3.5-ös [pom.xml](zh-backend/pom.xml) fájljából vedd át az `org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.14` függőséget a dependencies blokkba. Más Boot főverzióhoz ellenőrizd a kompatibilitást. Töltsd újra a Maven-projektet. A főosztály csomagja alá kerül az `entity`, `repository`, `dto`, `mapper`, `service` és `controller`.

### Angular a gyakorlómappa gyökeréből

```powershell
npx --yes @angular/cli@21 new zh-angular --routing --standalone --style=css --ssr=false --skip-git --defaults
```

Amíg az npm telepít, készítsd el az adatbázist. Elsőként a kurzusok GET végpontját kösd össze a táblázattal. Ha már látszanak a sorok, folytasd az írással, törléssel és a kapcsolattal.

## 1. PostgreSQL és Docker Compose

Hozd létre a `zh-backend/develop` könyvtárat. Ide kerül a [docker-compose.yml](zh-backend/develop/docker-compose.yml) és a [feladathoz adott SQL](zh-backend/develop/init-db.sql). Ha gyakorláskor csak az SQL-t veszed át, írd meg a Compose-fájlt az alábbi adatokból, majd hasonlítsd össze a mintával.

- A `zh-backend/develop/docker-compose.yml` már tartalmazza az `IU8FD2` Neptun-kódot a projektnévben, a `course_manager` felhasználót, a `Secret12345678.` jelszót és az `"5435:5432"` portleképezést. A bal oldal a gépről elérhető port, a jobb oldal a konténer portja. Ha másik külső port kell, a leképezés mellé kerüljön az elvárt `# 5435:5432` komment.
- A PostgreSQL 18 kötetét a `/var/lib/postgresql` útvonalon kell csatolni. Az `init-db.sql` maradjon a `/docker-entrypoint-initdb.d/` alatt. A szkript az első inicializáláskor hozza létre a `course_db` adatbázist, a táblákat és a mintaadatokat. A Compose-ban szereplő `POSTGRES_DB: pgdata` az inicializálás kiinduló adatbázisa.
- Az `application.yaml` tartalmát a [mintából](zh-backend/src/main/resources/application.yaml) írd meg. A gépen futó Java alkalmazás az 5435-ös portot használja. A jelszó végén a pont is számít. A backend HTTP-portja 8082.
- Ha a kötetet korábban más jelszóval inicializáltad, a Compose környezeti változó átírása önmagában nem módosítja a meglévő adatbázis-felhasználó jelszavát.

A gyökérmappából így indítható és ellenőrizhető az adatbázis:

```powershell
docker compose -f .\zh-backend\develop\docker-compose.yml up -d
docker compose -f .\zh-backend\develop\docker-compose.yml exec postgres pg_isready -U course_manager -d course_db
```

## 2. Entitások és repository-k

- Hozd létre a `Course` és `Student` osztályt `@Entity` annotációval. A `Long id` mezőre kerüljön `@Id` és `@GeneratedValue(strategy = GenerationType.IDENTITY)`. Írd meg a gettereket, settereket és hagyj paraméter nélküli konstruktort. A kurzus mezői `String name`, `Boolean archived = false`, a hallgatóé `String name`, `String email`. A kapcsolatot az 5. lépésben add hozzá.
- Hozd létre a `CourseRepository extends JpaRepository<Course, Long>` és `StudentRepository extends JpaRepository<Student, Long>` interfészeket. A használható örökölt műveletek a `findAll()`, `findById(id)`, `save(entity)` és hallgatónál a `deleteById(id)`.
- A kurzus repository saját lekérdezése legyen `List<Course> findAllByArchivedFalse();`. A Spring Data a névből állítja elő a szűrést. A kurzus törlését a service intézze az archiválási jelző átállításával.

## 3. Service-ek és DTO-mapping

A `CourseService` és a `StudentService` legyen Spring bean. Használj konstruktoros injektálást a repository interfészekhez és a mapperhez. Ha a service-ekhez interfészt vezetsz be, a controller azt kapja meg.

A válaszhoz a `CourseDTO` mezői `id, name`, a `StudentDTO` mezői `id, name, email`. A két Save DTO-ból hagyd ki az azonosítót. Készíts külön [CourseMapper](zh-backend/src/main/java/hu/mik/pte/prog5/zh/mapper/CourseMapper.java) és [StudentMapper](zh-backend/src/main/java/hu/mik/pte/prog5/zh/mapper/StudentMapper.java) osztályt. Ezt a három műveletet gyakorold emlékezetből.

```java
@Component
public class CourseMapper {
    public CourseDTO toDto(Course course) {
        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setName(course.getName());
        return dto;
    }

    public Course toEntity(SaveCourseDTO dto) {
        Course course = new Course();
        update(dto, course);
        return course;
    }

    public void update(SaveCourseDTO dto, Course course) {
        course.setName(dto.getName());
    }
}
```

Listánál a `repository.findAllByArchivedFalse().stream().map(mapper::toDto).toList()` minden rekordra meghívja a saját Java metódusodat. Hallgatónál másold az e-mailt is. Adatbázis nélkül a mintaprojektben a `.\mvnw.cmd "-Dtest=MapperTest" test` paranccsal ellenőrizheted a két mappert.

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

A kiírás a hallgató controller írási metódusainál `StudentDTO`-t, a service-ben `SaveStudentDTO`-t kér. Tartsd meg mindkét szignatúrát, és a beérkező `StudentDTO`-t a mapperrel alakítsd át `SaveStudentDTO`-vá. A létrehozásra adhatsz 201-es, a törlésre 204-es HTTP-választ. A kurzus controllerre tedd rá a `@CrossOrigin(origins = "http://localhost:4200")` annotációt.

## 5. Kurzusok és hallgatók kapcsolata

A `Course` legyen a JPA-kapcsolat tulajdonosa. A hallgatók halmazát `@ManyToMany` annotációval és `@JoinTable(name = "course_student", joinColumns = @JoinColumn(name = "course_id"), inverseJoinColumns = @JoinColumn(name = "student_id"))` beállítással kösd a meglévő kapcsolótáblához. Inicializáld a halmazt üresen. A kapcsolatból mellőzd a törlési kaszkádot, mert a hallgatók önálló entitások.

| HTTP | Útvonal | CourseService |
|---|---|---|
| GET | `/api/courses/{courseId}/students` | `listEnrolledStudents(courseId)` |
| PUT | `/api/courses/{courseId}/students/{studentId}` | `enrollStudent(studentId, courseId)` |
| DELETE | `/api/courses/{courseId}/students/{studentId}` | `dropStudent(studentId, courseId)` |

A listázás a kurzus hallgatóit tranzakción belül képezze `StudentDTO`-kká, mert a kapcsolat betöltése késleltetett lehet. Felvétel és levétel előtt mindkét rekordot keresd meg. A tranzakción belül módosítsd a kurzushoz tartozó halmazt. Az ismételt PUT ugyanazt a hozzárendelést eredményezze. Hallgató törlésénél a hozzá tartozó kurzusokat egy kapcsolatra szűrő repository-lekérdezéssel kérheted le, majd a tulajdonos oldali halmazokból távolítsd el a hallgatót.

## 6. OpenAPI és validáció

- Mindkét controllerhez adj `@Tag` leírást, és minden végponthoz rövid `@Operation(summary = "...")` összefoglalót, a három hozzárendelési végponttal együtt.
- A beérkező DTO-k név mezőin legyen `@NotBlank`, a hallgatói e-mail mezőn pedig `@NotBlank` és `@Email`. A hallgató controller a `StudentDTO`-t kapja, ezért azon is legyenek a korlátozások.
- A POST és PUT kérések törzsénél használj `@Valid @RequestBody`-t. Ellenőrizd a `http://localhost:8082/swagger-ui/index.html` oldalon, hogy az üres név és a hibás e-mail 400-at, a hiányzó rekord módosítása és törlése 404-et ad.

## 7. Angular kurzuslista

A `zh-angular` mappában futtasd a helyi CLI-t.

```powershell
npx ng generate component components/header --skip-tests
npx ng generate component components/course-list --type=component --skip-tests
npx ng generate service core/services/course --type=service --skip-tests
npx ng generate interface core/model/course model
```

Az interfész neve legyen `CourseDto`, a két mezője `id: number` és `name: string`. A generált osztályneveket ellenőrizd az importoknál. A [service](zh-angular/src/app/core/services/course.service.ts) konstruktorában kérj `HttpClient`-et. A lista lekérése `return this.http.get<CourseDto[]>(this.baseUrl);`. A [komponensben](zh-angular/src/app/components/course-list/course-list.component.ts) hozz létre egy `readonly courses = signal<CourseDto[]>([]);` mezőt. Az `ngOnInit`-ban hívd meg a `this.courseService.listCourses().subscribe(data => this.courses.set(data));` sort.

```html
<table>
  <thead><tr><th>ID</th><th>Név</th></tr></thead>
  <tbody>
    @for (course of courses(); track course.id) {
      <tr><td>{{ course.id }}</td><td>{{ course.name }}</td></tr>
    }
  </tbody>
</table>
```

| Fájl a `zh-angular/src/app/` alatt | Változtatás |
|---|---|
| `app.config.ts` | Vedd fel a `provideHttpClient()` providert, hogy a `CourseService` megkapja a `HttpClient`-et. |
| `app.routes.ts` | Rendeld a `courses` útvonalhoz a `CourseListComponent`-et, és irányítsd át az üres útvonalat ide `pathMatch: 'full'` beállítással. |
| `app.html` | Tedd az `<app-header />` elemet a router outlet fölé. Az `app.ts` imports tömbjében szerepeljen a `Header` és a `RouterOutlet`. |
| `components/header/header.ts`, `header.html` | Importáld a `RouterLink` direktívát, írd ki a Neptun-kódodat, jelenítsd meg a címet, és adj hozzá `routerLink="/courses"` hivatkozást. |
| `components/course-list/course-list.component.ts` | Az `ngOnInit()` hívja a `CourseService.listCourses()` metódust, és tárolja el a választ a sablonhoz. |
| `components/course-list/course-list.component.html` | Jeleníts meg táblázatot `ID` és `Név` oszloppal. Angular `@for` esetén használj `track course.id` követést. |
| `core/services/course.service.ts`, `core/model/course.model.ts` | A `http://localhost:8082/api/courses` URL egyezik a backenddel. A lista DTO alakját igazítsd a Java `CourseDTO`-hoz, amely jelenleg `id` és `name` mezőt tartalmaz. |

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

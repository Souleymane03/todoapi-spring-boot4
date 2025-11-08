# 📝 Application Todo - Démo Spring Boot 4 & Spring Framework 7

## 🎯 Objectif du Projet

Cette application Todo est une **démonstration simple** des nouvelles fonctionnalités introduites dans **Spring Boot 4** et **Spring Framework 7**, avec un focus particulier sur la **réduction du code boilerplate** pour les appels de services externes.

## ✨ Nouvelles Fonctionnalités Démontrées

### 1. **RestClient** - Le Nouveau Client HTTP Moderne

Spring Framework 7 introduit `RestClient`, qui remplace progressivement `RestTemplate` avec une **API fluent** plus moderne et lisible.

**Avant (RestTemplate) :**
```java
@Service
public class TodoService {
    private final RestTemplate restTemplate;
    
    public TodoService(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }
    
    public Todo getTodo(Long id) {
        ResponseEntity<Todo> response = restTemplate.getForEntity(
            "https://jsonplaceholder.typicode.com/todos/" + id,
            Todo.class
        );
        return response.getBody();
    }
}
```

**Maintenant (RestClient) :**
```java
@Service
public class TodoService {
    private final RestClient restClient;
    
    public TodoService(RestClient.Builder builder) {
        this.restClient = builder
            .baseUrl("https://jsonplaceholder.typicode.com")
            .build();
    }
    
    public Todo getTodo(Long id) {
        return restClient.get()
            .uri("/todos/{id}", id)
            .retrieve()
            .body(Todo.class);
    }
}
```

**Avantages :**
- ✅ API fluent plus expressive
- ✅ Chaînage de méthodes intuitif
- ✅ Moins de code répétitif
- ✅ Gestion d'erreurs améliorée

### 2. **@ImportHttpServices** - Déclaration Déclarative des Clients HTTP

Spring Framework 7 introduit une façon révolutionnaire de déclarer des clients HTTP sans code boilerplate.

**Avant :**
```java
@Configuration
public class HttpConfig {
    
    @Bean
    public HttpServiceProxyFactory proxyFactory(RestClient.Builder builder) {
        RestClient client = builder
            .baseUrl("https://api.example.com")
            .build();
        return HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(client))
            .build();
    }
    
    @Bean
    public TodoApiClient todoApiClient(HttpServiceProxyFactory factory) {
        return factory.createClient(TodoApiClient.class);
    }
    
    @Bean
    public UserApiClient userApiClient(HttpServiceProxyFactory factory) {
        return factory.createClient(UserApiClient.class);
    }
}
```

**Maintenant :**
```java
@ImportHttpServices(
    group = "todos",
    basePackages = "com.example.todo.client"
)
@Configuration
public class HttpConfig {
    // C'est tout ! 🎉
}
```

**Avantages :**
- ✅ **Jusqu'à 90% de code en moins**
- ✅ Configuration centralisée
- ✅ Auto-découverte des interfaces
- ✅ Gestion des groupes de services

### 3. **Interfaces HTTP Déclaratives**

Définissez vos clients HTTP avec de simples interfaces annotées :

```java
@HttpExchange("/todos")
public interface TodoApiClient {
    
    @GetExchange("/{id}")
    Todo getTodoById(@PathVariable Long id);
    
    @GetExchange
    List<Todo> getAllTodos();
    
    @PostExchange
    Todo createTodo(@RequestBody Todo todo);
    
    @PutExchange("/{id}")
    Todo updateTodo(@PathVariable Long id, @RequestBody Todo todo);
    
    @DeleteExchange("/{id}")
    void deleteTodo(@PathVariable Long id);
}
```

**Aucune implémentation nécessaire !** Spring génère automatiquement le proxy.

### 4. **Configuration Simplifiée avec Properties**

Spring Boot 4 permet de configurer les clients HTTP directement via `application.properties` :

```properties
# Configuration globale
spring.http.client.service.read-timeout=5s
spring.http.client.service.connect-timeout=2s

# Configuration par groupe
spring.http.client.service.group.todos.base-url=https://jsonplaceholder.typicode.com
spring.http.client.service.group.todos.read-timeout=3s

spring.http.client.service.group.users.base-url=https://api.users.com
spring.http.client.service.group.users.read-timeout=4s
```

### 5. **Gestion d'Erreurs Améliorée**

```java
public Todo getTodoWithErrorHandling(Long id) {
    return restClient.get()
        .uri("/todos/{id}", id)
        .retrieve()
        .onStatus(HttpStatusCode::is4xxClientError, 
            (request, response) -> {
                throw new TodoNotFoundException("Todo not found: " + id);
            })
        .onStatus(HttpStatusCode::is5xxServerError,
            (request, response) -> {
                throw new ExternalServiceException("Service unavailable");
            })
        .body(Todo.class);
}
```

## 🚀 Démarrage Rapide

### Prérequis

- Java 17+ (recommandé : Java 21 ou 25)
- Maven 3.8+ ou Gradle 8+
- Spring Boot 4.0.0+
- Spring Framework 7.0.0+

### Installation

```bash
# Cloner le projet
git clone https://github.com/votre-repo/spring-boot-4-todo-demo.git
cd spring-boot-4-todo-demo

# Compiler
mvn clean install

# Lancer l'application
mvn spring-boot:run
```

### Configuration

Créez un fichier `application.properties` :

```properties
# Configuration du serveur
server.port=8080

# Configuration des services externes
spring.http.client.service.group.jsonplaceholder.base-url=https://jsonplaceholder.typicode.com
spring.http.client.service.group.jsonplaceholder.read-timeout=5s
spring.http.client.service.group.jsonplaceholder.connect-timeout=2s

# Logs
logging.level.org.springframework.web.client=DEBUG
```

## 📚 Structure du Projet

```
src/main/java/com/example/todo/
├── TodoApplication.java           # Point d'entrée
├── config/
│   └── HttpClientConfig.java     # Configuration HTTP simplifiée
├── client/
│   ├── TodoApiClient.java        # Interface déclarative
│   └── UserApiClient.java        # Interface déclarative
├── controller/
│   └── TodoController.java       # REST Controller
├── service/
│   └── TodoService.java          # Logique métier
└── model/
    └── Todo.java                 # Modèle de données
```

## 🔥 Exemples d'Utilisation

### Exemple 1 : Appel GET Simple

```java
@RestController
@RequestMapping("/api/todos")
public class TodoController {
    
    private final TodoApiClient todoClient;
    
    public TodoController(TodoApiClient todoClient) {
        this.todoClient = todoClient;
    }
    
    @GetMapping("/{id}")
    public Todo getTodo(@PathVariable Long id) {
        return todoClient.getTodoById(id);
    }
}
```

### Exemple 2 : Appel POST avec Validation

```java
@PostMapping
public Todo createTodo(@Valid @RequestBody Todo todo) {
    return todoClient.createTodo(todo);
}
```

### Exemple 3 : Gestion des Erreurs

```java
@GetMapping("/{id}/safe")
public ResponseEntity<Todo> getTodoSafe(@PathVariable Long id) {
    try {
        Todo todo = todoClient.getTodoById(id);
        return ResponseEntity.ok(todo);
    } catch (RestClientException e) {
        return ResponseEntity.notFound().build();
    }
}
```

## 📊 Comparaison du Code Boilerplate

| Aspect | Spring Boot 3 | Spring Boot 4 | Réduction |
|--------|---------------|---------------|-----------|
| Configuration HTTP Client | ~30 lignes | ~5 lignes | **-83%** |
| Déclaration de beans | Manuel pour chaque client | Auto-découverte | **-100%** |
| Appels HTTP | RestTemplate verbeux | RestClient fluent | **-40%** |
| Gestion d'erreurs | Try-catch manuel | onStatus() intégré | **-60%** |

## 🎓 Ressources Complémentaires

- [Documentation Spring Framework 7](https://docs.spring.io/spring-framework/reference/)
- [Guide Spring Boot 4](https://spring.io/blog/2025/07/24/spring-boot-4-0-0-m1-available-now)
- [RestClient Guide](https://www.baeldung.com/spring-boot-restclient)
- [HTTP Service Client Enhancements](https://spring.io/blog/2025/09/23/http-service-client-enhancements)

## 🔍 Points Clés à Retenir

1. **RestClient** remplace progressivement RestTemplate avec une API plus moderne
2. **@ImportHttpServices** élimine le besoin de configuration manuelle des proxies
3. **Interfaces HTTP déclaratives** permettent de définir des clients sans implémentation
4. **Configuration par properties** rend la gestion des services externes plus flexible
5. **Moins de boilerplate = Code plus maintenable** et plus lisible

## 📝 Notes

- Cette application est une **preuve de concept** pour démontrer les nouvelles fonctionnalités
- Le code est intentionnellement simple pour faciliter la compréhension
- Spring Boot 4 et Spring Framework 7 sont encore en phase de développement (version milestone/RC)
- Pour la production, attendez la version stable (prévue fin 2025)

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à :
- Ouvrir une issue pour signaler un bug
- Proposer des améliorations
- Soumettre une pull request

## 📄 Licence

Ce projet est sous licence MIT - voir le fichier LICENSE pour plus de détails.

---

**Créé avec ❤️ pour démontrer la puissance de Spring Boot 4 et Spring Framework 7**
plugins { id("library-conventions") }

dependencies {
  api("org.springframework.boot:spring-boot-starter-web")
  api("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
  api("org.springframework.boot:spring-boot-starter-actuator")

  api(libs.problem.spring.web)
  api(libs.problem.jackson.datatype)
}

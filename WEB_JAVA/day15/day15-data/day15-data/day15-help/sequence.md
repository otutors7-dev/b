Day15's Agenda

Revise 
- Server Side Validations
Continue with Global Exception Handling
More end points in Job portal case study with REST APIs
Add Integration Test 
Logging Framework in Java
AOP
Enter Spring Security (If time permits)



Eg
@NotNull - non string & required
@NotBlank - string required
@NotEmpty - string |collection 
@Size - string size
@Min @Max - number
@Positive - > 0 number
@Pattern - regex
@Future..... - date | time 


@Valid @RequestBody CandidateRegDTO
- SC throws MethodArgumentNotValidException
- SC supplies Default exc handler
 - Error JSON Resp - timestamp,  status(SC 400) , message + error stack trace

To validate @RequestParam | @PathVariable
Add validation annotations 
+ @Validated - controller class

- SC throws ConstraintViolationException
- SC supplies Default exc handler
 - Error JSON Resp - timestamp,  status(SC 400) , message + error stack trace














3.  Why do we need to add centralized(Global) exception handling ?

3.1 Spring boot supplies a default exception handler
which sends JSON error object containing -
timestamp , error code , error mesg n error stack trace to the clnt (which is totally un desirable)
You can't even catch P.L failures(validation failures) , using try-catch block.
3.2 In case of Business Logic (B.L) failures (detected in service layer & delegated to controller)
 - you need to  add a try- catch block in every req handling method of the rest controller .
But it will lead to too many try catch blocks in RestController methods
3.3 Common solution - 
 - Add custom global exception handler

How will you add it ?
Development steps
1. Create a separate global exception handler class -
Add class level annotation
@ControllerAdvice | @RestControllerAdvice
@RestControllerAdvice = @ControllerAdvice + @ResponseBody implicitly added over all exception handling methods.
=> Spring bean containing common exception handling advice .
This exc handler is supplying a common advice to all REST controllers saying ,
Do Not Add exception handling logic separately BUT add it ONLY in this class.
2. Add method level annotation 
- @ExceptionHandler

eg : ResourceNotFoundException
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<?> handleResourceNotFoundException(ResourceNotFoundException e)
{
return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Failed",e.getMessage()));
}
Or you can add a common exception handling method (equivalent to catch-all)

Solve more endpoints

1. Candidate Registration

{
  "loginDetails": {
    "fullName": "Riya Pathak",
    "email": "riya@gmail.com",
    "password": "riya#1234"
  },
  "phone": "9812345670",
  "highestQualification": "B Tech",
  "totalExperienceInYears": 2,
  "dob": "2000-12-25",
  "address": "Pune",
  "linkedinUrl": "http://linkein.com"
}






2. On candidate dashboard
- Get My Applied jobs
Input - candidate id 
Response - applied on ,job title , salary , location , application status

JobApplicationRepository 
@Query("""
   select new com.jobportal.dtos.AppliedJob(ja.createdOn,j.title,j.salary,j.location,ja.status)  from JobApplication ja 
join ja.appliedJob j
where ja.applicant.id=:cid 
""")
- List<AppliedJob> getMyAppliedJobs(@Param("cid") Long candidateId);

3. Apply for job
Input
- candidate id , job id , cover letter
 


Service Layer Integration Test 
- Write for Success
- Write for Error

Eg. @Test
    @DisplayName("Should throw ResourceNotFoundException when job status is not AVAILABLE")
    void applyForJob_UnavailableJob_ThrowsNotFound() {
        JobApplicationRequest request = new JobApplicationRequest(
                activeCandidate.getId(),
                closedJob.getId(),
                "Cover letter"
        );

        assertThatThrownBy(() -> jobApplicationService.applyForJob(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Invalid Job Id or JOb un available");
    }



Controller Layer Test


@WebMvcTest(JobApplicationController.class)

class JobApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobApplicationService applicationService;

    private static final String BASE_URL = "/job-applications"; 

   

    @Test
    @DisplayName("GET /available/{candidateId} -> 204 No Content when list is empty")
    void getAvailableJobs_WhenListIsEmpty_Returns204NoContent() throws Exception {
        Long candidateId = 1L;
        when(applicationService.getAvailableJobsByCandidate(candidateId))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get(BASE_URL + "/available/{candidateId}", candidateId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(applicationService).getAvailableJobsByCandidate(candidateId);
    }

    @Test
    @DisplayName("GET /available/{candidateId} -> 404 Not Found when candidate ID is invalid")
    void getAvailableJobs_WhenCandidateNotFound_Returns404() throws Exception {
        Long invalidCandidateId = 99L;
        when(applicationService.getAvailableJobsByCandidate(invalidCandidateId))
                .thenThrow(new ResourceNotFoundException("Invalid candidate id"));

        mockMvc.perform(get(BASE_URL + "/available/{candidateId}", invalidCandidateId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(applicationService).getAvailableJobsByCandidate(invalidCandidateId);
    }
}






6. Spring AOP
- Aspect Oriented Programming
 - Exam objective
- worthy of project addition !
Objective - 
 Intercept each & every incoming request to this backend application & log it
(Logger Framework SLF4J - simple logging facade for Java)





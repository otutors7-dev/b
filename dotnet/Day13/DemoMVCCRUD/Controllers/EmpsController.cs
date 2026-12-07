using DemoMVCCRUD.Models;
using Microsoft.AspNetCore.Cors;
using Microsoft.AspNetCore.Mvc;

// For more information on enabling Web API for empty projects, visit https://go.microsoft.com/fwlink/?LinkID=397860

namespace DemoMVCCRUD.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [EnableCors(policyName: "AllowAll")]
    public class EmpsController : ControllerBase
    {

        SbdbContext db = new SbdbContext();

        // GET: api/<EmpsController>
        [HttpGet]
        public IEnumerable<Employee> Get()
        {
            //return new List<Employee>{

            //    new Employee() { No = 11, Name = "Sumit1", Address = "Pune1" },
            //    new Employee() { No = 12, Name = "Sumit2", Address = "Pune2" },
            //    new Employee() { No = 13, Name = "Sumit3", Address = "Pune3" },
            //    new Employee() { No = 14, Name = "Sumit4", Address = "Pune4" },
            //    new Employee() { No = 15, Name = "Sumit5", Address = "Pune5" }
            //};
            return db.Employees.ToList();
        }

        
        // POST api/<EmpsController>
        [HttpPost]
        public void Post([FromBody] Employee employee)
        {
            db.Employees.Add(employee);
            db.SaveChanges();
        }

        // PUT api/<EmpsController>/5
        [HttpPut("{id}")]
        public void Put(int id, [FromBody] Employee employee)
        {
            var existingEmployee = db.Employees.Find(id);
            if (existingEmployee != null)
            {
                existingEmployee.Name = employee.Name;
                existingEmployee.Address = employee.Address;
                // Update other properties as needed

                db.SaveChanges();
            }
        }

        // DELETE api/<EmpsController>/5
        [HttpDelete("{id}")]
        public void Delete(int id)
        {
            var employee = db.Employees.Find(id);
            if (employee != null)
            {
                db.Employees.Remove(employee);
                db.SaveChanges();
            }
        }
    }
}

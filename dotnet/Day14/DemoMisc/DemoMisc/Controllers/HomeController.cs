using DemoMisc.Models;
using Microsoft.AspNetCore.Mvc;
using System.Diagnostics;

namespace DemoMisc.Controllers
{
    public class HomeController : Controller
    {

        private ISBLogger _logger = null;


        public HomeController(ISBLogger logger)
        {
            _logger = logger;
        }

        //public HomeController(IEnumerable<ISBLogger> loggers)
        //{
        //}

        //public HomeController(IConfiguration configuration)
        //{

        //    string dbConnectionDetails = configuration.GetConnectionString("DefaultConnection");

        //}

        public IActionResult Index()
        {
            return View();
        }

        public IActionResult Privacy()
        {
            return View();
        }

        [ResponseCache(Duration = 0, Location = ResponseCacheLocation.None, NoStore = true)]
        public IActionResult Error()
        {
            return View(new ErrorViewModel { RequestId = Activity.Current?.Id ?? HttpContext.TraceIdentifier });
        }
    }

   
}

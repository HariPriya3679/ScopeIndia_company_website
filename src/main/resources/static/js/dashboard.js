
    function confirmSignUp() {
        const course = document.getElementById('course').value;
        if (!course) {
            alert("Please select a course before signing up.");
            return false;
        }
        return confirm(`Are you sure you want to sign up for "${course}"?`);
    }


   document.getElementById('search-course').addEventListener('change', function () {
       const query = this.value;

       if (query.length < 2) {
           document.getElementById('results').innerHTML = '';
           return;
       }

       fetch('/api/courses/search?term=' + encodeURIComponent(query))
           .then(res => res.json())
           .then(data => {
               const container = document.getElementById('results');
               container.innerHTML = '';

               if (data.length === 0) {
                   container.innerHTML = '<p class="text-muted">No matching courses found.</p>';
                   return;
               }

               data.forEach(course => {
                   const form = document.createElement('form');
                   form.className = 'd-flex justify-content-between align-items-center border p-2 mb-2 bg-white';
                   form.method = 'get';
                   form.action = '/courses/signup/' + course.id; // your signup endpoint

                   form.innerHTML =`
                       <div>
                           <strong class="text-dark">${course.courseName}</strong><br>

                       </div>
                       <button type="submit" class="btn btn-success">Sign Up</button>
                   `;
                   container.appendChild(form);
               });
           });
   });
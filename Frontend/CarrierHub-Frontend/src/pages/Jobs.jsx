import { useContext, useEffect,useState } from 'react';
import { apiFetch } from '../api/api'
import {AuthContext} from '../context/AuthContext'


function Jobs()

{
    const [jobs,setJobs] = useState([])
    const [error,setError]= useState('')
    const {role} = useContext(AuthContext)

     const handleApply =async (jobId)=>{
        const response = await apiFetch('/api/application',{
            method:'POST',
            body:JSON.stringify({
                jobId:jobId
            })

        })
        const text = await response.text()

          if(response.ok)
          {
            alert('Application submitted Sucessfully!')
          }
          else{
            alert(text||`Application  failed: ${response.status}`)
          }
     }

    useEffect(()=>
{
    apiFetch('/api/jobs',{
        method:'GET'
    })
    .then(response=>
    { 
        if(!response.ok)
        {
        
            throw new  Error(`Request Failed:${response.status}`)
        }
    
        return response.json()
    })
    .then(data=> {
        console.log(data)
        setJobs(data)
    })

    .catch(error =>{
        console.log(error)
        setError(error.message)
    })

},[])

    return (

        <div>
            <h1>Jobs</h1>
            {error &&  <p>{error}</p>}
            {jobs.map(job=>(
                <div key ={job.id}>
                    <h2>{job.title}</h2>
                    <p>{job.description}</p>
                    <p>{job.location}</p>
                    <p>salary:{job.salary}</p>
                    {role === 'JOB_SEEKER' && <button onClick={()=>handleApply(job.id)}>Apply</button>}
                    
                </div>

            ))}
        </div>
    )
}


export default Jobs 
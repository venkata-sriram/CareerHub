import {useEffect,useState} from  'react'

import{apiFetch} from '../api/api'


function MyApplications() {

  const[applications,setApplications]= useState([])
  const[error,setError]=useState('')

  useEffect(()=>{
    apiFetch('/api/application',{
      method:'GET'
    })
    .then(response =>{
      if(!response.ok){
                throw new Error(`Request failed:${response.status}`)
      }
      return response.json()
    })
    .then(data =>{
      setApplications(data)
    })
    .catch(error=>{
        setError(error.message)
    })
    
  },[])


  return(
    <div>
        <h1>My Applications</h1>

        {error &&<p>{error}</p>}

        {applications.map(application => (
          <div key ={application.id}>
            <p>
              Application ID:{application.id}
            </p>
            <p>
              Job ID:{application.jobId}
            </p>
            <p>
              Status:{application.status}
            </p>
            <p>Applied at:{application.appliedAt}</p>

         </div>
         ))}
    </div>
  

)


}

export default MyApplications

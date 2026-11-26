
import {useEffect,useState} from 'react'
import{apiFetch} from '../api/api'


function EmployerApplications(){
   const [applications,setApplications] = useState([])
   const [error,setError] = useState('')
   const[selectedStatus,setSelectedStatus]=useState({})
   const [loading,setLoading]=useState(true)
   const[updating,setUpdating]=useState(false)
   


   useEffect(() => {
      
  
      apiFetch('/api/application/employer',{
        method:'GET'
      })
      
      .then( response=> {
        if(!response.ok)
        {
            throw new Error(`Request Failed ${response.status}`)

        }
        else{
            return response.json()
        }
        })

        .then(data=>{
            setApplications(data)
        })
        .catch(error =>{
            setError(error.message)
        })
        .finally(()=>{
            setLoading(false)
        })

     

    

   },[])

   const handleStatusUpdate = async (applicationId)=>{
    
    const status = selectedStatus[applicationId]
    setUpdating(true)
    try{
    const response = await apiFetch(`/api/application/${applicationId}/status`,{
        method:'PUT',
            body:JSON.stringify({
                status:status
            })
        }
    )
    const text =await response.text()
    if(response.ok)
    {
        setApplications(prevApplications =>
            prevApplications.map(application=>
                application.id === applicationId
                ?{...application,status:status}
                :application
            )
        )
        alert('Application status updated sucessfully!')
    }
    else{
        alert(text ||`Update failed ${response.status}`)
    }
    }
    catch(error) {
        alert(error.message)
    }
    finally{
       setUpdating(false)
    }
   }
   



    return(
        
       <div>
            <h1>Employee Applications</h1>
            {loading && <p>laoding applications....</p>}
            {error && <p>{error}</p>}

            {applications.map(application => (
                <div key={application.id}>
                   
                   <p>Application ID:{application.id}</p>
                   <p>USER Id:{application.userId}</p>
                   <p>JOb Id:{application.jobId}</p>
                   <select value={selectedStatus[application.id]||application.status}
                   onChange={(event)=>setSelectedStatus({
                    ...selectedStatus,
                    [application.id]:event.target.value})}
                    >
                    <option value="APPLIED">APPLIED</option>
                    <option value="SHORTLISTED">SHORTLISTED</option>
                    <option value="REJECTED">REJECTED</option>

                   </select>
                   <button onClick={()=> handleStatusUpdate(application.id)}
                    disabled={updating}
                    >{updating ? 'updating...' : 'UpdateStatus'}</button>
                   <p>Appliced at:{application.appliedAt}</p>
                   <hr/>

                </div>

            )

            )}
       </div>
    )
}

export default EmployerApplications
import {useState} from'react'
import {useNavigate} from 'react-router-dom'
import {apiFetch} from '../api/api'


function CreateJob()
{
   const [message,setMessage] =useState('')
   const [formData,setFormData] = useState({
        title: '',
        description: '',
        location: '',
        salary: '',
        experience: '',
        companyId: ''
    })
   const navigate = useNavigate()
    const handleCreateJob = async(event) =>{
        event.preventDefault()
       const response = await apiFetch('/api/jobs',{
            method:'POST',
        body:JSON.stringify(formData)
        })
        const text = await response.text()
        if(response.ok)
        {
            setMessage('Job created Sucessfully!')

            setTimeout(()=>{
                navigate('/jobs')
            },1000)
        }
        else{
            setMessage(text|| ` Request failed:${response.status}` )
        }
        
    }


const  handleChange = (event)=>{
    setFormData({
        ...formData,
        [event.target.name]: event.target.value
    
    })
  }
  return (


    <div>
        <h1>Create Job</h1>
        {message && <p>{message}</p>}
        <form onSubmit={handleCreateJob}>
            <input type="text" name="title"  placeholder="Job title" value={formData.title} onChange={handleChange}/>
            <br /><br />
            <textarea type="text" name="description" placeholder="description" value={formData.description} onChange={handleChange}/>
            <br /><br />
            <input type="text" name="location" placeholder="location"value={formData.location} onChange={handleChange} />
            <br /><br />
             <input type="number" name="salary" placeholder="salary" value={formData.salary} onChange={handleChange} />
            <br /><br />
            <input type="number" name="experience" placeholder="experience" value={formData.experience} onChange={handleChange} />
            <br /><br />
             <input type="number" name="companyId" placeholder="companyId" value={formData.companyId} onChange={handleChange} />
            <br /><br />
           
             <button type="submit">Create Job</button>
             
        </form>
    </div>
  )


}

export default  CreateJob
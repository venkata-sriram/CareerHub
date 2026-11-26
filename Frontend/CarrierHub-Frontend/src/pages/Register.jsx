import{ useState } from 'react'
import { useNavigate} from 'react-router-dom'
import {API_URL} from '../api/api'

function Register()
{
      const  [message,setMessage]=useState('')
     
      const navigate = useNavigate()
  
    const handleRegister= async (event)=> {
        event.preventDefault()

        const response = await fetch(`${API_URL}/api/user`,{

            method:'POST',
            headers:{
                'Content-Type' : 'application/json'
            },
            body:JSON.stringify(formData)
        })
       
        const data =  await response.json()
        if(response.ok)
        {
           setMessage('sucessful Registration')
           setTimeout(()=>{
             navigate('/login')
           },1000)
        }
        else{
            setMessage(data.message || 'Registartion failed')
        }
        console.log(data)
    }
    const [formData,setFormData] = useState({
        name:'',
        email:'',
        password:'',
        role:''}
      )

      const handleChange =(event) =>
      {
        setFormData({
        ...formData,
        [event.target.name] :event.target.value
        })
      }
    return(
      
        <div>
            <h1>Register</h1>
            {message && <p>{message}</p>}
            <form onSubmit={handleRegister}>
               
            <input type="text" name="name" placeholder="Enter name" value={formData.name} onChange={handleChange}/> <br /><br />
            <input type="email" name="email" placeholder="Enter  email" value={formData.email} onChange={handleChange}/> <br /> <br />
            <input type="password" name="password" placeholder="Enter password" value={formData.password} onChange={handleChange}/><br /> <br />
            <input type="text" name="role" placeholder="Enter role" value={formData.role} onChange={handleChange}/>

            <br /><br />
            <button type = "submit">Register</button>

            </form>
        </div>
    )
}
export default Register
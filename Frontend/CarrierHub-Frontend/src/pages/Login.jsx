import { useState } from 'react'
import{ useNavigate } from 'react-router-dom'
import {AuthContext} from '../context/AuthContext'
import {useContext} from 'react'
import {API_URL} from '../api/api'

function Login()
{
    const {setToken,setRole} = useContext(AuthContext)
    const navigate = useNavigate()
    const [email,setEmail]= useState('')
    const [password,setPassword]=useState('')
    
    const handleLogin = async (event) =>
    {
        event.preventDefault()
           
        const response = await fetch(`${API_URL}/api/user/login`,{
            method:'POST',
            headers: {
                'Content-Type':'application/json'
            },
            body: JSON.stringify({
               email:email,
               password:password

            })


        })
        const data = await response.json()
        if(response.ok)
        {
            localStorage.setItem("token",data.token)
            localStorage.setItem("role",data.role)
            setToken(data.token)
            setRole(data.role)
            navigate('/jobs')
            
           
        }
        else{
           console.log(data)
        }
        
        
    }
    return (
        <div>
            <h1>Login</h1>
            
            <form onSubmit= {handleLogin}>
             <input type="email" placeholder="Enter email" value={email} onChange={(event)=> setEmail(event.target.value)}  />

             <br /><br />

             <input type="password" placeholder="Enter password"  value={password} onChange={(event)=>setPassword(event.target.value)}/>
            <br /><br />

            <button type = "submit">Login</button>
              

            </form>
        </div>
    )
}
export default Login
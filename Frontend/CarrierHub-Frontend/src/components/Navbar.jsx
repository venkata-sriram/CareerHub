import { Link } from 'react-router-dom'
import {AuthContext} from '../context/AuthContext'
import {useContext} from 'react'



function Navbar()
{
    const {token,setToken,role,setRole} = useContext(AuthContext)
    const handleLogout=()=>{

        localStorage.removeItem('token')
        localStorage.removeItem('role')
        setToken(null)
        setRole(null)
    }
    return(
        <nav className="navbar">
            <h2 className="logo">CarrerHub</h2>
             
            <div className="nav-links">
                <Link to="/">Home</Link>
                <Link to="/jobs">Jobs</Link>
                {token ?(<>
                {  role ==="EMPLOYER" &&
                (<>
                 <Link to='/create-job'>Create Job</Link>
                   <Link to="/employer-applications">Applications</Link>
                   
                   </>
                   )}

                   {role==="JOB_SEEKER" && (
                    <Link to="/my-applications">My Applications</Link>
                   )}
                    
                        <button onClick={handleLogout}>LogOut</button>
                    </>
                    ):(
                 <>
                <Link to="/login">Login</Link>
                <Link to="/register">Register</Link>
                
                </>  
                )}

            </div>
        </nav>
    )
}

export default Navbar
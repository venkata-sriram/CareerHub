export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8088'

export async function apiFetch(endpoint,options ={}){
    const token = localStorage.getItem('token')

    const response = await fetch(`${API_URL}${endpoint}`,{
        ...options,

        headers:{
            'Content-Type':'application/json',
            ...(token && {
                Authorization:`Bearer ${token}`
            }),
            ...options.headers
        }

    })

    return response
}
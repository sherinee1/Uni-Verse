// Initialize map
const map = L.map('map', {
    crs: L.CRS.Simple,
    minZoom: -2,
    maxZoom: 2,
    zoomControl: true
});

// Initialize marker layer
const markerLayer = L.layerGroup().addTo(map);

// Navigation control variables
let routingControl = null;
let startPoint = null;
let endPoint = null;
let isSelectingStart = false;
let isSelectingEnd = false;

const imagePanel = L.control({ position: 'bottomright' });

imagePanel.onAdd = function(map) {
    const div = L.DomUtil.create('div', 'image-panel');
    div.style.display = 'none';
    return div;
};

imagePanel.addTo(map);

// Function to handle navigation between points
function startNavigation() {
    isSelectingStart = true;
    alert('Click on the map to select your starting point');
}

function clearNavigation() {
    if (routingControl) {
        if (routingControl instanceof L.Polyline) {
            map.removeLayer(routingControl);
        } else {
            map.removeControl(routingControl);
        }
        routingControl = null;
    }
    markerLayer.clearLayers();
    startPoint = null;
    endPoint = null;
    isSelectingStart = false;
    isSelectingEnd = false;
}

// key pathway nodes (intersections, stairs, entrances)
const pathNodes = {
    'main_entrance': { coords: [218.64686, 805.49989], type: 'entrance', connects: ['main_hub','main_entrance_artspathway','main_entrance_commercepathway','main_entrance_sciencepathway'] },
    'entrance': { coords: [14.75928, 1546.00004], type: 'entrance', connects: ['pathway1','pathway2','pathway3','pathway4','pathway7','main_entrance'] },
    'main_hub': { coords: [315, 805], type: 'intersection', connects: ['main_entrance', 'arts_corridor', 'commerce_corridor', 'science_corridor'] },
    'main_entrance_artspathway': { coords:  [242.98260, 746.25003], type: 'pathway', connects: ['arts_corridor1', 'arts_stairs_g']},
    'main_entrance_commercepathway': { coords:   [242.04746, 806.50006], type: 'pathway', connects: ['commerce_stairs_g','commerce_corridor1']},
    'main_entrance_sciencepathway': { coords:   [366.10574, 776.50006], type: 'pathway', connects: ['science_corridor1']},
    'old_building_entrance': { coords:  [1579.81321, 625.25001], type: 'entrance', connects: ['old_building_pathway1','stairs','science_building_entrance','pathway12']},
    'science_building_entrance': { coords:   [682.31621, 776.00004], type: 'entrance', connects: ['pathway11','stairs','old_building_entrance','pathway12']},
    'library_building_entrance': { coords:   [1378.23648, 378.75001], type: 'entrance', connects: ['pathway12','old_building_entrance','stairs','canteen_seating_area']},
    'pathway1': { coords:  [146.32109, 1546.25004], type: 'pathway', connects: ['entrance','pathway2']},
    'pathway2': { coords:  [143.31968, 1365.00002], type: 'pathway', connects: ['pathway3','pathway7']},
    'pathway3': { coords:  [142.31920, 1119.00000], type: 'pathway', connects: ['pathway4','two_wheeler_parking_pathway1','four_wheeler_parking_pathway1']},
    'pathway4': { coords:  [138.56744, 775.99996], type: 'pathway', connects: ['main_entrance','pathway5','pathway3']},
    'pathway5': { coords:  [136.28713, 533.75002], type: 'pathway', connects: ['pathway6','pathway4']},
    'pathway6': { coords:  [133.53583, 187.74998], type: 'pathway', connects: ['pathway5','two_wheeler_parking_pathway2']},
    'pathway7': { coords:  [296.64183, 1362.25005], type: 'pathway', connects: ['four_wheeler_parking_pathway2','pathway8','pathway2']},
    'pathway8': { coords:  [599.03389, 1334.75005], type: 'pathway', connects: ['four_wheeler_parking_pathway2','pathway9']},
    'pathway9': { coords:  [597.78331, 1024.00001], type: 'pathway', connects: ['pathway8','two_wheeler_parking_pathway3','pathway10']},
    'pathway10': { coords: [1297.80998, 1033.75002], type: 'pathway', connects: ['pathway9','two_wheeler_parking_pathway3','pathway11']},
    'pathway11': { coords: [1301.81186, 623.99997], type: 'pathway', connects: ['two_wheeler_parking_pathway4','two_wheeler_parking_pathway5','stairs']},
    'pathway12': { coords:  [1366.84241, 393.24995], type: 'pathway', connects: ['pathway13','library_building_entrance','old_building_entrance','stairs','canteen_seating_area']},
    'pathway13': { coords:  [1462.36680, 438.75001], type: 'pathway', connects: ['pathway12','old_corridor3','old_corridor4']},
    'two_wheeler_parking_pathway1': { coords:  [56.52902, 1143.00003], type: 'pathway', connects: ['pathway3']},
    'two_wheeler_parking_pathway2': { coords:  [238.58519, 188.99998], type: 'pathway', connects: ['pathway6']},
    'two_wheeler_parking_pathway3': { coords:  [900.12314, 968.00001], type: 'pathway', connects: ['pathway9','pathway10']},
    'two_wheeler_parking_pathway4': { coords:  [1260.02526, 571.50004], type:'pathway', connects: ['pathway11']},
    'two_wheeler_parking_pathway5': { coords:  [1374.84617, 655.74998], type: 'pathway', connects: ['pathway11']},
    'four_wheeler_parking_pathway1': { coords: [32.01750, 1108.00002], type: 'pathway', connects: ['pathway3']},
    'four_wheeler_parking_pathway2': { coords: [364.42367, 1386.25005], type: 'pathway', connects: ['pathway7','pathway8']},
    'stairs': {coords:   [1367.59277, 576.24997], type: 'stairs', connects: ['pathway11','pathway12','old_building_entrance']},
    'canteen_seating_area': {coords: [352.07050, 606.75003], type: 'entrance', connects: ['library_building_entrance','pathway12']},
    
    // Arts Building
    'arts_stairs_g': { coords: [243.72968, 710.75070], type: 'stairs', connects: ['arts_corridor1','arts_corridor4', 'arts_stairs_1','main_entrance'] },
    'arts_stairs_1': { coords:  [248.97968, 590.25201], type: 'stairs', connects: ['arts_stairs_g', 'arts_stairs_2', 'arts_corridor1_1st floor','arts_corridor2_1st floor', 'arts_corridor4_1st floor'] },
    'arts_stairs_2': { coords:  [245.97968, 468.25334], type: 'stairs', connects: ['arts_stairs_1', 'arts_corridor1_2nd floor','arts_corridor2_2nd floor','arts_corridor4_2nd floor'] },
    'arts_corridor1': { coords:  [277.97968, 697.25085], type: 'corridor', connects: ['main_entrance', 'arts_stairs_g','arts_corridor2','arts_corridor4'] },
    'arts_corridor2': { coords:  [324.05568, 659.50003], type: 'corridor', connects: ['main_entrance', 'arts_stairs_g', 'arts_corridor1']},
    'arts_corridor3': { coords: [274.53242, 626.00003], type: 'corridor', connects: ['main_entrance', 'arts_stairs_g', 'arts_corridor1', 'arts_corridor2' ]},
    'arts_corridor4': { coords:  [229.01103, 660.00003], type: 'corridor', connects: ['main_entrance', 'arts_stairs_g', 'arts_corridor1', 'arts_corridor2', 'arts_corridor3']},
    'arts_corridor1_1st floor': { coords:  [282.97968, 573.50220], type: ['arts_stairs_1', 'arts_corridor2_1st floor', 'arts_corridor4_1st floor']},
    'arts_corridor2_1st floor': { coords:  [317.58460, 536.50001], type: ['arts_stairs_1', 'arts_corridor1_1st floor', 'arts_corridor3_1st floor']},
    'arts_corridor3_1st floor': { coords:  [284.81920, 503.25001], type: ['arts_stairs_1', 'arts_corridor2_1st floor', 'arts_corridor4_1st floor']},
    'arts_corridor4_1st floor': { coords:  [250.80322, 537.00001], type: ['arts_stairs_1','arts_corridor1_1st floor', 'arts_corridor3_1st floor']},
    'arts_corridor1_2nd floor': { coords:  [282.47968, 450.25354], type: [ 'arts_stairs_2','arts_corridor2_2nd floor', 'arts_corridor4_2nd floor']},
    'arts_corridor2_2nd floor': { coords:  [318.29829, 415.75001], type: ['arts_stairs_1','arts_corridor1_2nd floor', 'arts_corridor3_2nd floor']},
    'arts_corridor3_2nd floor': { coords:  [283.78207, 383.25001], type: ['arts_stairs_1','arts_corridor2_2nd floor', 'arts_corridor4_2nd floor']},
    'arts_corridor4_2nd floor': { coords:  [250.26633, 417.75001], type: ['arts_stairs_1','arts_corridor3_2nd floor', 'arts_corridor1_2nd floor']},
    
    // Commerce Building
    'commerce_stairs_g': { coords:  [254.00787, 840.50002], type: 'stairs', connects: ['commerce_corridor1','commerce_corridor4', 'commerce_stairs_1','main_entrance'] },
    'commerce_stairs_1': { coords:   [254.25798, 967.50003], type: 'stairs', connects: ['commerce_stairs_g', 'commerce_stairs_2', 'commerce_corridor1_1st floor','commerce_corridor2_1st floor','commerce_corridor4_1st floor'] },
    'commerce_stairs_2': { coords:   [253.75775, 1093.25004], type: 'stairs', connects: ['commerce_stairs_1', 'commerce_corridor1_2nd floor','commerce_corridor2_2nd floor','commerce_corridor4_2nd floor'] },
    'commerce_corridor1': { coords:   [288.27396, 855.00002], type: 'corridor', connects: ['main_entrance', 'commerce_stairs_g','commerce_corridor2','commerce_corridor4'] },
    'commerce_corridor2': { coords:   [314.53630, 892.75002], type: 'corridor', connects: ['main_entrance', 'commerce_stairs_g', 'commerce_corridor1']},
    'commerce_corridor3': { coords: [289.27443, 927.00003], type: 'corridor', connects: ['main_entrance', 'commerce_stairs_g', 'commerce_corridor1', 'commerce_corridor2']},
    'commerce_corridor4': { coords:   [261.51139, 889.00002], type: 'corridor', connects: ['main_entrance','commerce_stairs_g', 'commerce_corridor1', 'commerce_corridor2', 'commerce_corridor3']},
    'commerce_corridor1_1st floor': { coords:  [285.76762, 980.75005], type: ['commerce_stairs_1', 'commerce_corridor2_1st floor', 'commerce_corridor4_1st floor']},
    'commerce_corridor2_1st floor': { coords:  [319.53348, 1016.00005], type: ['commerce_stairs_1', 'commerce_corridor1_1st floor', 'commerce_corridor3_1st floor']},
    'commerce_corridor3_1st floor': { coords:  [288.01868, 1053.50006], type: ['commerce_stairs_1', 'commerce_corridor2_1st floor', 'commerce_corridor4_1st floor']},
    'commerce_corridor4_1st floor': { coords:  [255.00317, 1019.00005], type: ['commerce_stairs_1','commerce_corridor1_1st floor', 'commerce_corridor3_1st floor']},
    'commerce_corridor1_2nd floor': { coords:   [286.76809, 1105.25006], type: [ 'commerce_stairs_2','commerce_corridor2_2nd floor', 'commerce_corridor4_2nd floor']},
    'commerce_corridor2_2nd floor': { coords:   [318.78313, 1142.75007], type: ['commerce_stairs_1','commerce_corridor1_2nd floor', 'commerce_corridor3_2nd floor']},
    'commerce_corridor3_2nd floor': { coords:   [287.26832, 1176.25007], type: ['commerce_stairs_1','commerce_corridor2_2nd floor','commerce_corridor4_2nd floor']},
    'commerce_corridor4_2nd floor': { coords:  [253.77302, 1143.75005], type: ['commerce_stairs_1','commerce_corridor3_2nd floor',     'commerce_corridor1_2nd floor']},
    
    // Science Building
    'science_stairs_g': { coords:  [520.52443, 807.75003], type: 'stairs', connects: ['science_corridor1','science_corridor4', 'science_stairs_1','main_entrance'] },
    'science_stairs_1': { coords:  [707.86245, 808.00003], type: 'stairs', connects: ['science_stairs_g', 'science_stairs_2', 'science_corridor1_1st floor','science_corridor2_1st floor','science_corridor4_1st floor'] },
    'science_stairs_2': { coords:  [894.70023, 806.75003], type: 'stairs', connects: ['science_stairs_1', 'science_corridor1_2nd floor','science_corridor2_2nd floor','science_corridor4_2nd floor'] },
    'science_corridor1': { coords: [536.46215, 778.00003], type: 'corridor', connects: ['main_entrance', 'science_stairs_g','science_corridor2','science_corridor4'] },
    'science_corridor2': { coords: [598.49130, 760.00002], type: 'corridor', connects: ['main_entrance', 'science_stairs_g', 'science_corridor1']},
    'science_corridor3': { coords: [652.26656, 778.75003], type: 'corridor', connects: ['main_entrance', 'science_stairs_g', 'science_corridor1', 'science_corridor2']},
    'science_corridor4': { coords: [598.74141, 795.25003], type: 'corridor', connects: ['main_entrance','science_stairs_g', 'science_corridor1', 'science_corridor2',  'science_corridor3']},
    'science_corridor1_1st floor': { coords:  [721.58589, 778.50003], type: ['science_stairs_1', 'science_corridor2_1st floor', 'science_corridor4_1st floor']},
    'science_corridor2_1st floor': { coords:  [789.09446, 757.00005], type: ['science_stairs_1', 'science_corridor1_1st floor','science_corridor3_1st floor']},
    'science_corridor3_1st floor': { coords:  [851.62384, 776.50005], type: ['science_stairs_1', 'science_corridor2_1st floor', 'science_corridor4_1st floor']},
    'science_corridor4_1st floor': { coords:  [786.09305, 801.50005], type: ['science_stairs_1','science_corridor1_1st floor', 'science_corridor3_1st floor']},
    'science_corridor1_2nd floor': { coords:  [912.65251, 780.00005], type: [ 'science_stairs_2','science_corridor2_2nd floor', 'science_corridor4_2nd floor']},
    'science_corridor2_2nd floor': { coords:  [968.62102, 756.00005], type: ['science_stairs_1','science_corridor1_2nd floor', 'science_corridor3_2nd floor']},
    'science_corridor3_2nd floor': { coords:  [1039.65439, 793.50005], type: ['science_stairs_1','science_corridor2_2nd floor','science_corridor4_2nd floor']},
    'science_corridor4_2nd floor': { coords:  [969.62149, 796.50005], type: ['science_stairs_1','science_corridor3_2nd floor', 'science_corridor1_2nd floor']},
    
    // Old Building
    'old_stairs_g1': { coords:  [1681.86468, 671.75002], type: 'stairs', connects: ['old_corridor1', 'old_corridor2','old_corridor4','old_stairs_1_1'] },
    'old_stairs_g2': { coords:  [1558.05593, 439.00000], type: 'stairs', connects: ['old_corridor6', 'old_stairs_1_2'] },
    'old_stairs_1_1': { coords: [1862.19987, 721.25004], type: 'stairs', connects: ['old_stairs_g1' ,'old_corridor1_1st floorC'] },
    'old_stairs_1_2': { coords: [1635.59235, 409.99999], type: 'stairs', connects: ['old_stairs_g2', 'old_corridor1_1st floorH'] },
    'old_corridor1': { coords:  [1608.67860, 671.00004], type: ['old_building_entrance', 'old_corridor2','old_corridor3','old_corridor4']},
    'old_corridor2': { coords:  [1654.19998, 672.00004], type: ['old_stairs_g1','old_corridor1','old_corridor3', 'old_corridor4'] },
    'old_corridor3': { coords:  [1649.19763, 762.00005], type: 'corridor', connects: ['old_corridor1', 'old_corridor2','old_corridor4'] },
    'old_corridor4': { coords:  [1640.19340, 628.50003], type: 'corridor', connects: ['old_corridor1', 'old_corridor2','old_corridor3'] },
    'old_corridor5': { coords:  [1593.17131, 528.00002], type: 'corridor', connects: ['old_corridor4', 'old_corridor6','pathway13'] },
    'old_corridor6': { coords:  [1583.16661, 464.00001], type: ['old_corridor5','old_stairs_g2','pathway13'] },
    'old_corridor1_1st floorH': { coords: [1658.10399, 371.25000], type: 'corridor', connects: ['old_stairs_1_2', 'old_corridor2_1st floorH','old_corridor3_1st floorH'] },
    'old_corridor2_1st floorH': { coords: [1612.58260, 358.00000], type: 'corridor', connects: ['old_corridor1_1st floorH', 'old_corridor3_1st floorH','old_stairs_1_2'] },
    'old_corridor3_1st floorH': { coords: [1701.12420, 383.50000], type: 'corridor', connects: ['old_corridor1_1st floorH', 'old_corridor2_1st floorH','old_stairs_1_2'] },
    'old_corridor1_1st floorC': { coords: [1821.68084, 720.50004], type: 'corridor', connects: ['old_stairs_1_1', 'old_corridor2_1st floorC','old_corridor3_1st floorC'] },
    'old_corridor2_1st floorC': { coords: [1797.41944, 754.50004], type: 'corridor', connects: ['old_corridor1_1st floorC', 'old_corridor3_1st floorC'] },
    'old_corridor3_1st floorC': { coords: [1797.16932, 797.00004], type: 'corridor', connects: ['old_corridor2_1st floorC', 'old_corridor1_1st floorC'] },

    //Library_Building
    'library_stairs_g1': { coords: [1400.74705, 291.75000], type: 'stairs', connects: ['library_building_entrance', 'library_corridor1','library_corridor2','library_corridor3','library_corridor4','library_stairs_g2'] },
    'library_stairs_g2': { coords: [1425.25857, 337.75000], type: 'stairs', connects: ['library_corridor1','library_corridor2','library_building_entrance','library_stairs_1'] },
    'library_stairs_1':  { coords: [1462.77620, 238.24999], type: 'stairs', connects: ['library_stairs_g2', 'library_corridor1_1st floor'] },
    'library_corridor1': { coords: [1375.73530, 336.25000], type: 'corridor', connects: ['library_building_entrance', 'library_corridor2'] },
    'library_corridor2': { coords: [1404.49882, 337.75000], type: 'corridor', connects: ['library_stairs_g1', 'library_stairs_g2','library_corridor1'] },
    'library_corridor3': { coords: [1455.52279, 337.25000], type: 'corridor', connects: ['library_stairs_g1'] },
    'library_corridor4': { coords: [1399.24635, 311.25000], type: 'corridor', connects: ['library_stairs_g1', 'library_stairs_g2','library_corridor2'] },
    'library_corridor1_1st floor': { coords: [1441.51621, 238.24999], type: 'corridor', connects: ['library_stairs_1', 'library_corridor2_1st floor'] },
    'library_corridor2_1st floor': { coords: [1408.50070, 238.74999], type: 'corridor', connects: ['library_corridor1_1st floor', 'library_corridor3_1st floor'] },
    'library_corridor3_1st floor': { coords: [1384.73953, 228.49999], type: 'corridor', connects: ['library_corridor2_1st floor',  'library_corridor4_1st floor'] },
    'library_corridor4_1st floor': { coords: [1343.47015, 228.24999], type: 'corridor', connects: ['library_corridor3_1st floor'] }
};

// find nearest pathway node to a point
function findNearestNode(point, floor, building) {
    let nearestNode = null;
    let minDistance = Infinity;
    
    // Filter the  nodes based on building and floor if provided
    Object.entries(pathNodes).forEach(([id, node]) => {
        if (building && !id.includes(building.toLowerCase())) return;
        
        const distance = Math.sqrt(
            Math.pow(point[0] - node.coords[0], 2) + 
            Math.pow(point[1] - node.coords[1], 2)
        );
        
        if (distance < minDistance) {
            minDistance = distance;
            nearestNode = { id, ...node };
        }
    });
     return nearestNode;
}

// find path between nodes using breadth-first search
function findPath(startNode, endNode) {
    if (!startNode || !endNode) {
        console.log('Invalid start or end node');
        return null;
    }

    const queue = [[startNode.id]];
    const visited = new Set([startNode.id]);
    
    while (queue.length > 0) {
        const path = queue.shift();
        const currentNodeId = path[path.length - 1];
        const currentNode = pathNodes[currentNodeId];
        
        if (currentNodeId === endNode.id) {
            return path;
        }
        
        //check currentNode and its connections exist
        if (currentNode && currentNode.connects) {
            for (const nextNodeId of currentNode.connects) {
                if (!visited.has(nextNodeId)) {
                    visited.add(nextNodeId);
                    queue.push([...path, nextNodeId]);
                }
            }
        }
    }
     // If no path found, return direct path
    return [startNode.id, endNode.id];
}

// Modified calculateRoute function to use pathway nodes
function calculateRoute(start, end) {
    console.log('Calculating route from', start, 'to', end);
    
    if (routingControl) {
        if (routingControl instanceof L.Polyline) {
            map.removeLayer(routingControl);
        } else {
            map.removeControl(routingControl);
        }
        routingControl = null;
    }

    // Clear previous markers
    markerLayer.clearLayers();

    // Find nearest nodes to start and end points
    const startNode = findNearestNode(start);
    const endNode = findNearestNode(end);
    
    if (!startNode || !endNode) {
        console.error('Could not find nearest nodes');
        return;
    }

    // Find path through nodes
    const nodePath = findPath(startNode, endNode);
    
    if (!nodePath || nodePath.length === 0) {
        console.error('No path found');
        return;
    }

    // Convert node path to coordinates
    const routePoints = [
        start, // Start with the actual start point
        ...nodePath.map(nodeId => pathNodes[nodeId].coords), // Add all intermediate node points
        end // End with the actual end point
    ];

    // Create a polyline for the route
    const routeLine = L.polyline(routePoints, {
        color: 'blue',
        weight: 4,
        opacity: 0.8,
        dashArray: '10, 10',
        className: 'routing-line'
    });
    
    // Add the line to the map
    routeLine.addTo(map);
    
    // Store the polyline for later removal
    routingControl = routeLine;

    // Add markers for start and end points
    const startMarker = L.marker(start, {
        icon: L.divIcon({
            className: 'location-marker',
            html: 'S',
            iconSize: [20, 20]
        })
    }).addTo(markerLayer);

    const endMarker = L.marker(end, {
        icon: L.divIcon({
            className: 'location-marker',
            html: 'E',
            iconSize: [20, 20]
        })
    }).addTo(markerLayer);

    // Add markers for pathway nodes (for debugging)
    nodePath.forEach(nodeId => {
        const node = pathNodes[nodeId];
        L.marker(node.coords, {
            icon: L.divIcon({
                className: 'location-marker pathway-node',
                html: '•',
                iconSize: [10, 10]
            })
        }).addTo(markerLayer);
    });

    // Fit the map to show the entire route
    const bounds = L.latLngBounds(routePoints);
    map.fitBounds(bounds, {
        padding: [50, 50]
    });
}

// Map and building configuration
const quadrantSize = 1000;

// Building definitions
function createBuilding(name, coordinates, floors = ['Ground Floor', 'First Floor', 'Second Floor']) {
    return {
        name: name,
        floors: floors,
        coordinates: coordinates,
        floorPlans: floors.reduce((plans, floor) => {
            const prefix = name.split('_')[0].toLowerCase();
            const suffix = floor === 'Ground Floor' ? 'g' : floor.split(' ')[1];
            plans[floor] = `${prefix}-${suffix}.png`;
            return plans;
        }, {})
    };
}

const buildings = {
    'Arts_Building': createBuilding('Arts_Building', [285.60786, 674.50007]),
    'Science_Building': createBuilding('Science_Building', [598.12548, 777.00007]),
    'Commerce_Building': createBuilding('Commerce_Building', [285.59987, 881.50006]),
    'Old_Building': createBuilding('Old_Building', [1627.76391, 630.50007]),
    'Library_Building': createBuilding('Library_Building', [1339.62854, 359.50004], ['Ground Floor', 'First Floor'])
};

let currentFloor = 'Ground Floor';

//loading indicator
const loadingIndicator = document.createElement('div');
loadingIndicator.id = 'loading-indicator';
loadingIndicator.style.display = 'block';
loadingIndicator.textContent = 'Loading map...';
document.querySelector('body').appendChild(loadingIndicator);

const mapSections = [
    {
        url: 'tiles/Bottom-Left.png',
        bounds: [[0, 0], [quadrantSize, quadrantSize]]
    },
    {
        url: 'tiles/Bottom-Right.png',
        bounds: [[0, quadrantSize], [quadrantSize, quadrantSize * 2]]
    },
    {
        url: 'tiles/Top-Left.png',
        bounds: [[quadrantSize, 0], [quadrantSize * 2, quadrantSize]]
    },
    {
        url: 'tiles/Top-Right.png',
        bounds: [[quadrantSize, quadrantSize], [quadrantSize * 2, quadrantSize * 2]]
    }
];

// map bounds
const totalBounds = [[0, 0], [quadrantSize * 2, quadrantSize * 2]];
map.setMaxBounds(totalBounds);

// Loading all sections at once
let loadedImages = 0;
const totalImages = mapSections.length;

function onImageLoad() {
    loadedImages++;
    loadingIndicator.textContent = `Loading map... ${Math.round((loadedImages/totalImages) * 100)}%`;
    if (loadedImages === totalImages) {
        loadingIndicator.style.display = 'none';
    }
}

// Loading all sections with optimized options
mapSections.forEach(section => {
    L.imageOverlay(section.url, section.bounds, {
        interactive: false,
        bubblingMouseEvents: false,
        keepBuffer: 2
    })
        .on('load', onImageLoad)
        .addTo(map);
});

// Initialize map view
map.fitBounds(totalBounds);
map.setView([quadrantSize, quadrantSize], -1);

//  locations based on the actual floor plan
const locations = {
    'rooms': [
        {
            name: 'Entrance',
            coords: [10.18744, 1543.99414]
        },
        {
            name: 'Main Entrance',
            coords:  [218.64686, 805.49989],
            floor: 'Ground Floor'
        },
        {
            name: 'Table Tennis',
            coords: [348.64687, 801.24994],
            floor: 'Ground Floor'
        },
        {
            name: 'Security Office',
            coords: [315, 842.5],
            floor: 'Ground Floor',
            type: 'room'
        },
        {
            name: 'Canteen',
            coords: [ 323.5, 610.25],
            floor: 'Ground Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Canteen Seating Area',
            coords: [345.89687, 622.75188],
            floor: 'Ground Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Language Room',
            coords:  [346.14687, 695.50109],
            floor: 'Ground Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Staff Room',
            coords:  [332.14687, 710.50093],
            floor: 'Ground Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-1',
            coords:  [221.39686, 566.75353],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-2',
            coords: [219.14686, 531.50391],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-3',
            coords: [221.64686, 492.75433],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-4',
            coords: [266.39687, 486.00440],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Staff Room Arts-3',
            coords:   [310.39687, 485.25441],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Girls Common Room',
            coords: [342.89688, 493.75432],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-5',
            coords: [349.89688, 523.25400],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Staff Room Arts-2',
            coords: [345.64687, 581.00095],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Staff Room Arts-1',
            coords:   [326.39687, 589.50085],
            floor: 'First Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-6',
            coords: [226.64686, 438.50091],
            floor: 'Second Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-7',
            coords:  [221.39686, 407.00126],
            floor: 'Second Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-8',
            coords: [223.39686, 371.25164],
            floor: 'Second Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-9',
            coords:  [288.14687, 363.50173],
            floor: 'Second Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-10',
            coords:   [343.89687, 371.25164],
            floor: 'Second Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Class Room A-11',
            coords:  [347.39687, 401.50111],
            floor: 'Second Floor',
            building: 'Arts_Building',
            type: 'room'
        },
        {
            name: 'Boys Common Room',
            coords: [341, 860.75],
            floor: 'Ground Floor',
            building: 'main_block',
            type: 'room'
        },
        {
            name: 'Gymnasium',
            coords:   [345.89687, 902.74566],
            floor: 'Ground Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'N.C.C Room',
            coords:  [347.39687, 943.75071],
            floor: 'Ground Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'N.S.S Room',
            coords:  [338.39687, 940.75074],
            floor: 'Ground Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Sport Exchange',
            coords:  [317.14687, 943.75071],
            floor: 'Ground Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Stationary',
            coords:   [245.64686, 931.25084],
            floor: 'Ground Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Meeting Room',
            coords:  [345.64687, 974.00038],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-6',
            coords:  [349.39687, 1030.24976],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-5',
            coords:  [348.14687, 1063.74940],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-4',
            coords:   [285.39686, 1071.24932],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-3',
            coords:  [228.39686, 1061.74942],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-2',
            coords:   [226.14686, 1020.49987],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-1',
            coords:  [229.39686, 979.25032],
            floor: 'First Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Staff Room-1',
            coords:   [322.64687, 1094.49907],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Staff Room-2',
            coords:  [347.39687, 1100.49900],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-13',
            coords:  [351.39687, 1140.24857],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'MSC Mathematics Laboratory',
            coords:   [350.14687, 1166.24828],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-12',
            coords:   [351.14687, 1188.49804],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-11',
            coords:  [313.39687, 1194.99797],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-10',
            coords:  [267.14686, 1194.74797],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-9',
            coords:   [229.14686, 1189.24803],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Store Room-1',
            coords:   [226.39686, 1164.49830],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-8',
            coords:  [223.14686, 1137.74859],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Class Room C-7',
            coords:   [231.14686, 1101.74899],
            floor: 'Second Floor',
            building: 'Commerce_Building',
            type: 'room'
        },
        {
            name: 'Exam Hall',
            coords:    [599.14686, 738.75116],
            floor: 'Ground Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Administration Store',
            coords: [ 648,738],
            floor: 'Ground Floor',
            building: 'main_block',
            type: 'room'
        },
        {
            name: 'Non-Teaching common room',
            coords:    [672.89687, 746.50108],
            floor: 'Ground Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Administration office',
            coords: [ 654.5, 816.75],
            floor: 'Ground Floor',
            building: 'main_block',
            type: 'room'
        },
        {
            name: 'Principle Office',
            coords:   [607.39686, 817.25031],
            floor: 'Ground Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Counselor Room',
            coords:   [544.14686, 822.00026],
            floor: 'Ground Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Vice Principal-2',
            coords:    [525.64686, 821.00027],
            floor: 'Ground Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry store-2',
            coords:    [709.39686, 739.00110],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry lab 1',
            coords:   [731.64686, 737.50112],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Preparation Room',
            coords:    [756.14686, 736.50113],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Fuming CH',
            coords:    [777.14687, 736.75113],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry Lab-2',
            coords:    [805.14687, 736.75113],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Classroom-S1',
            coords:    [833.64687, 737.00113],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Classroom-S2',
            coords:   [855.39687, 737.00113],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry Staff Room 2',
            coords:   [866.14688, 756.75091],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry Staff Room 1',
            coords:     [864.64687, 801.25032],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Classroom-S3',
            coords:    [855.89687, 819.25012],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry Store/Room',
            coords:    [823.29687, 819.75079],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Chemistry Lab',
            coords:    [786.79686, 820.25118],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Common Room',
            coords:  [718.79686, 818.50120],
            floor: 'First Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Staff & Store Room',
            coords:   [894.04686, 750.00073],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Class Room-S5',
            coords:   [900.04687, 734.75090],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Preparation Room Zoology',
            coords:   [932.04687, 735.75089],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Store Room 2',
            coords:   [959.54687, 734.50090],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Zoology Lab 2',
            coords:   [989.29687, 737.00101],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Class Room S7',
            coords:   [1031.54687, 749.50087],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Zoology department',
            coords:   [1050.54687, 751.50085],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Zoology StaffRoom',
            coords:  [1057.54687, 767.50067],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Geography Staff Room',
            coords:   [1056.04687, 815.00016],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Geography Resource Room',
            coords:  [1046.79687, 832.49997],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Store Room-3',
            coords:  [1020.59374, 834.50085],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Biotech Lab',
            coords:  [977.09373, 821.00100],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Class Room S4',
            coords:   [917.09373, 820.00101],
            floor: 'Second Floor',
            building: 'Science_Building',
            type: 'room'
        },
        {
            name: 'Library',
            coords:    [1333.59374, 334.50283],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Research centre',
            coords:    [1438.09375, 370.50244],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Mcom Staff Room',
            coords:     [1325.09374, 255.00370],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'M.COM Conference Room',
            coords:    [1309.59374, 221.00407],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'DR.P.A.Patil',
            coords:     [1328.09374, 183.50448],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'M.COM-I',
            coords:     [1349.59374, 184.00447],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'M.COM-III',
            coords:    [1367.09375, 185.00446],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'M.COM-II',
            coords:     [1457.59375, 253.00372],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'DR.Sathish H.O.D P.G. Dept of Commerce & Research',
            coords:    [1411.09375, 263.00361],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Dept of Physics',
            coords:      [1523.59376, 517.00085],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Physics Lab-1',
            coords:      [1643.09377, 502.50100],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Physics Classroom',
            coords:     [1653.09377, 472.50133],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Physics HOD Room',
            coords:     [1668.09378, 451.00156],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Conference Room',
            coords:      [1570.09377, 425.00185],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Physics Lab-2',
            coords:      [1553.09376, 453.00154],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Class Room H-3',
            coords:       [1600.09377, 392.00221],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Class Room H-2',
            coords:       [1632.09377, 331.50287],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Class Room H-1',
            coords:      [1723.09378, 355.00261],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Class Room H-4',
            coords:       [1687.09374, 412.00253],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Botany Lab-1',
            coords:       [1601.59373, 620.00027],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Botany Lab-2',
            coords:        [1601.09373, 646.99998],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Botany Staff Room',
            coords:       [1674.59374, 632.50013],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Washroom for Teachers',
            coords:       [1707.09374, 620.00027],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Washroom for Professors',
            coords:       [1706.59374, 646.49998],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Botany Lab-3',
            coords:        [1607.09373, 769.99864],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Konkani Department',
            coords:       [1650.59374, 810.99819],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'TY Botany Class Rooms',
            coords:       [1697.59374, 767.99866],
            floor: 'Ground Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Computer science Staff Room',
            coords:       [1753.59375, 759.49875],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Computer Science Class Room',
            coords:        [1757.09375, 805.49825],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Computer Science lab-3',
            coords:        [1846.09376, 802.49828],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Computer Science lab-2',
            coords:       [1846.09376, 771.49862],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Computer Science lab-1',
            coords:       [1847.09376, 747.99888],
            floor: 'First Floor',
            building: 'Old_Building',
            type: 'room'
        },
        {
            name: 'Auditorium',
            coords:        [713.09373, 1920.99466],
            type: 'room'
        },
        {
            name: 'Ground',
            coords:       [1171.59373, 1647.49764],
        },
        {
            name: 'two_wheeler_parking1',
            coords:       [56.52902, 1143.00003],
        },
        {
            name: 'two_wheeler_parking2',
            coords:       [238.58519, 188.99998],
        },
        {
            name: 'two_wheeler_parking3',
            coords:       [900.12314, 968.00001],
        },
        {
            name: 'two_wheeler_parking4',
            coords:       [1653.59788, 671.75001],
        },
        {
            name: 'two_wheeler_parking5',
            coords:       [1374.84617, 655.74998],
        },
        {
            name: 'four_wheeler_parking1',
            coords:       [32.01750, 1108.00002],
        },
        {
            name: 'four_wheeler_parking2',
            coords:       [364.42367, 1386.25005],
        },
    ]
};

// Loading room coordinates from JSON
fetch('room-coordinates.json')
    .then(response => response.json())
    .then(data => {
        console.log('Room coordinates data:', data);
        locations['rooms'] = data.map(room => ({
            name: room.name,
            coords: [room.bounds.topLeft[1], room.bounds.topLeft[0]],
            floor: room.floor || 'Ground Floor',
            building: room.building || 'main_block',
            type: room.type || 'room'
        }));
        console.log('Processed room locations:', locations['rooms']);
    })
    .catch(error => console.error('Error loading room coordinates:', error));

// Loading names from Coordinates_Names.txt
fetch('Coordinates_Names.txt').then(response => response.text()).then(data => {
        const names = data.split('\n')
            .map(name => name.trim())
            .filter(name => name !== '');
        console.log('Loaded names:', names);
        populateDropdown(names);
    })
    .catch(error => console.error('Error loading coordinate names:', error));

// Function to populate all location dropdowns
function populateDropdown(names) {
    const dropdowns = ['name-dropdown', 'start-location', 'end-location'];
    
    dropdowns.forEach(dropdownId => {
        const dropdown = document.getElementById(dropdownId);
        // Clear existing options except the first one
        dropdown.innerHTML = '<option value="">Select a location</option>';

        names.sort().forEach(name => {
            const option = document.createElement('option');
            option.value = name;
            option.textContent = name;
            dropdown.appendChild(option);
        });
    });
}

// Function to handle navigation from dropdown selections
function startNavigationFromSelection() {
    const startLocationName = document.getElementById('start-location').value;
    const endLocationName = document.getElementById('end-location').value;

    if (!startLocationName || !endLocationName) {
        alert('Please select both start and end locations');
        return;
    }

    navigateBetweenLocations(startLocationName, endLocationName);
}

// Event listener for dropdown selection
document.getElementById('name-dropdown').addEventListener('change', (e) => {
    const selectedName = e.target.value;
    
    // Clear previous markers
    markerLayer.clearLayers();
    
    // Find the location in data
    const location = locations.rooms.find(room => room.name === selectedName);
    if (location) {
        // Add marker for the selected location
        const marker = L.marker(location.coords, {
            icon: L.divIcon({
                className: 'location-marker selected',
                html: `<div class="marker-content">${location.name[0]}</div>`,
                iconSize: [30, 30]
            })
        });
        
        marker.bindPopup(`
            <strong>${location.name}</strong><br>
            Building: ${buildings[location.building].name}<br>
            Floor: ${location.floor}
        `).openPopup();
        
        marker.addTo(markerLayer);

        map.setView(location.coords, 0, {
            animate: true,
            duration: 1
        });

        showBuilding(location.building);
        switchFloor(location.building, location.floor);
    }
});

// Add building markers to the map
Object.entries(buildings).forEach(([id, building]) => {
    const marker = L.marker(building.coordinates, {
        icon: L.divIcon({
            className: 'building-marker',
            html: building.name[0],
            iconSize: [30, 30]
        })
    }).addTo(map);

    marker.bindPopup(`
        <div class="building-popup">
            <strong>${building.name}</strong><br>
            ${building.floors.length} Floors<br>
            ${building.image ? `<img src="images/buildings/${building.image}" alt="${building.name}" style="width: 200px; margin: 10px 0;">` : ''}
            <button class="view-inside-btn" onclick="showBuilding('${id}')">View Inside</button>
        </div>
    `);
});

// Function to show building details
function showBuilding(buildingId) {
    const building = buildings[buildingId];
    if (!building) return;

    // Update building panel
    const panel = document.getElementById('buildingPanel');
    document.getElementById('buildingName').textContent = building.name;
    panel.classList.add('active');
    
    // floor buttons
    const floorControls = document.querySelector('.floor-controls');
    floorControls.innerHTML = building.floors.map(floor => `
        <button class="floor-btn" data-floor="${floor}">
            ${floor === 'Ground Floor' ? 'G' : 
              floor === 'Terrace' ? 'T' : 
              floor.split(' ')[1][0]}
        </button>
    `).join('');

    document.querySelectorAll('.floor-btn').forEach(button => {
        button.addEventListener('click', () => switchFloor(buildingId, button.dataset.floor));
    });

    // Show first floor by default
    switchFloor(buildingId, building.floors[0]);
}

// Function to switch floors
function switchFloor(buildingId, floor) {
    currentFloor = floor;
    const building = buildings[buildingId];

    // Update button states
    document.querySelectorAll('.floor-btn').forEach(button => {
        button.classList.toggle('active', button.dataset.floor === floor);
    });

    // Clear existing markers
    markerLayer.clearLayers();

    // Add markers for current floor
    Object.values(locations).forEach(category => {
        category.forEach(location => {
            if (location.building === buildingId && location.floor === floor) {
                const marker = L.marker(location.coords, {
                    icon: L.divIcon({
                        className: 'location-marker',
                        html: location.name[0],
                        iconSize: [20, 20]
                    })
                });
                
                marker.bindPopup(`
                    <strong>${location.name}</strong><br>
                    Floor: ${location.floor}
                `);
                
                marker.addTo(markerLayer);
            }
        });
    });
}

// Function to close building panel
function closePanel() {
    const panel = document.getElementById('buildingPanel');
    panel.classList.remove('active');
    markerLayer.clearLayers();
}

// search functionality
document.getElementById('search-input').addEventListener('input', function(e) {
    const searchTerm = e.target.value.toLowerCase();
    const resultsContainer = document.getElementById('search-results');
    
    if (!searchTerm) {
        resultsContainer.innerHTML = '';
        return;
    }
    
    const matchingLocations = locations.rooms.filter(room => 
        room.name.toLowerCase().includes(searchTerm)
    ).slice(0, 8);
    
    if (matchingLocations.length > 0) {
        resultsContainer.innerHTML = matchingLocations.map(location => `
            <div class="search-result" onclick="handleLocationSelect('${location.name}')">
                <div>${location.name}</div>
                <div class="result-details">${location.floor || 'Ground Floor'} - ${buildings[location.building]?.name || 'Main Building'}</div>
            </div>
        `).join('');
    } else {
        resultsContainer.innerHTML = '';
    }
});

// Function to handle location selection from search
function handleLocationSelect(locationName) {
    const location = locations.rooms.find(room => room.name === locationName);
    if (location) {
        navigateToLocation(location);
    }
}

// Hide search results when clicking outside
document.addEventListener('click', function(e) {
    if (!e.target.closest('#search-input') && !e.target.closest('#search-results')) {
        document.getElementById('search-results').innerHTML = '';
    }
});

// Function to navigate to location
function navigateToLocation(location) {

    map.setView(location.coords, 1);
    
    // Show building interior
    showBuilding(location.building);
    
    // Switch to correct floor
    switchFloor(location.building, location.floor);
    
    // Clear previous markers and add new marker
    markerLayer.clearLayers();
    const marker = L.marker(location.coords, {
        icon: L.divIcon({
            className: 'location-marker',
            html: '📍',
            iconSize: [30, 30]
        })
    });
    
    // Create popup content
    const popupContent = `
        <div class="location-popup">
            <strong>${location.name}</strong><br>
            Floor: ${location.floor}<br>
            Building: ${buildings[location.building]?.name || location.building}
        </div>
    `;
    
    marker.bindPopup(popupContent);
    marker.addTo(markerLayer);
    
    // Clear search input and results
    document.getElementById('search-input').value = '';
    document.getElementById('search-results').innerHTML = '';
    
    // Clear dropdown selection
    document.getElementById('name-dropdown').value = '';
}

// Remove image-related styles
const styles = `
    .search-result {
        padding: 8px;
        cursor: pointer;
        border-bottom: 1px solid #eee;
    }
    
    .search-result:hover {
        background: #f5f5f5;
    }
    
    .result-details {
        font-size: 0.8em;
        color: #666;
    }
`;

// Add styles to document
const styleSheet = document.createElement("style");
styleSheet.textContent = styles;
document.head.appendChild(styleSheet);

// Function to navigate between two locations by name
function navigateBetweenLocations(startLocationName, endLocationName) {
    const startLocation = locations.rooms.find(room => room.name === startLocationName);
    const endLocation = locations.rooms.find(room => room.name === endLocationName);

    if (startLocation && endLocation) {
        calculateRoute(startLocation.coords, endLocation.coords);
    } else {
        alert('One or both locations not found');
    }
}

window.showBuilding = showBuilding;
window.switchFloor = switchFloor;
window.navigateToLocation = navigateToLocation;
window.closePanel = closePanel;
window.startNavigation = startNavigation;
window.clearNavigation = clearNavigation;
window.startNavigationFromSelection = startNavigationFromSelection;
window.handleLocationSelect = handleLocationSelect;